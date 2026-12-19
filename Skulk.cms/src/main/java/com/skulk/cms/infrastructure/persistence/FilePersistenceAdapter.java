
package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.FileEntity;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.infrastructure.persistence.jpa.JpaFileRepository;
import com.skulk.cms.infrastructure.persistence.mapper.FilePersistenceMapper;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.infrastructure.persistence.mapper.group.GroupPersistenceMapper;
import com.skulk.cms.application.dto.file.FileFilterDto;
import com.skulk.cms.application.dto.fileExplorer.FileExplorerDto;
import com.skulk.cms.application.dto.fileExplorer.FileExplorerFilterDto;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.exceptions.AccessDeniedException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.repository.FileRepository;
import com.skulk.cms.infrastructure.persistence.specification.FileSpecification;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FilePersistenceAdapter implements FileRepository {
    private final JpaFileRepository jpaRepository;
    private final FilePersistenceMapper mapper;
    private final GroupPersistenceMapper groupMapper;
    private final UserPersistenceMapper userMapper;
    private final UserPersistenceAdapter userAdapter;
    private final GroupPersistenceAdapter groupAdapter;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public File save(File file) {
        FileEntity entity = mapper.toEntity(file);
        FileEntity savedEntity = jpaRepository.save(entity);

        // O mapper cria "referências" só com o id (grupo/usuário). Recarrega a entidade do banco
        // para que grupo e usuários venham completos antes de converter de volta para o domínio.
        entityManager.flush();
        entityManager.refresh(savedEntity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<File> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<File> findByPath(String path) {
        return jpaRepository.findByPath(path).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<File> findByCode(String code) { return jpaRepository.findByCode(code).map(mapper::toDomain); }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByCode(String code) { return jpaRepository.existsByCode(code); }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull File> findAll(FileFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull FileEntity> specification = FileSpecification.withFilter(filterDto);

        return jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<File> findLatestByFileNameAndTarget(String fileName, Group group, User receiver) {
        GroupEntity groupEntity = group != null ? groupMapper.toEntity(group) : null;
        UserEntity receiverEntity = receiver != null ? userMapper.toEntity(receiver) : null;

        return jpaRepository.findLatestByFileNameAndTarget(fileName, groupEntity, receiverEntity)
                .map(mapper::toDomain);
    }

    @Override
    public List<Integer> findAllVersionsByCode(String code) {
        return jpaRepository.findAllVersionsByCode(code);
    }

    public Optional<File> findByCodeAndVersion(@NotBlank(message = "To get versions you must insert a file code.") String code, Integer version) {
        return jpaRepository.findByCodeAndVersion(code, version).map(mapper::toDomain);
    }

    @Transactional(readOnly = true)
    public Page<@NonNull FileExplorerDto> findFilesByUrl(FileExplorerFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        User loggedUser = userAdapter.findByUrl(filterDto.userUrl())
                .orElseThrow(() -> new EntityNotFoundException("User was not found with this Url"));
        Long loggedUserId = loggedUser.getId();

        Specification<@NonNull FileEntity> scope;

        if (filterDto.groupUrl() != null) {
            Group group = groupAdapter.findByTccUrl(filterDto.groupUrl())
                    .orElseThrow(() -> new EntityNotFoundException("Group was not found with this Url"));

            if (!groupAdapter.isUserMember(loggedUser.getUrl(), group.getCode())) {
                throw new AccessDeniedException("O usuário não possui permissão para acessar os arquivos deste grupo.");
            }

            Long groupId = group.getId();
            scope = (root, query, cb) -> cb.equal(root.get("group").get("id"), groupId);
        } else {
            Long targetUserId = null;
            if (filterDto.receiveUrl() != null) {
                targetUserId = userAdapter.findByUrl(filterDto.receiveUrl())
                        .orElseThrow(() -> new EntityNotFoundException("Receiver (User) was not found with this Url"))
                        .getId();
            }
            scope = FileSpecification.withUserFiles(loggedUserId, targetUserId);
        }

        Specification<@NonNull FileEntity> specification = scope.and(FileSpecification.isLatestVersion());

        Page<File> fileDomainPage =  jpaRepository.findAll(specification, pageable).map(mapper::toDomain);

        return fileDomainPage.map(file -> {
            String fileName = file.getFileName();
            String extension = "";
            if (fileName != null && fileName.contains(".")) {
                extension = fileName.substring(fileName.lastIndexOf(".") + 1);
            }

            return new FileExplorerDto(
                    fileName,
                    extension,
                    file.getPath(),
                    file.getUploadDate(),
                    file.getVersion()
            );
        });
    }
}
 