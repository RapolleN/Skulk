package com.skulk.cms.infrastructure.persistence.mapper;

import com.skulk.cms.infrastructure.persistence.entity.FileEntity;
import com.skulk.cms.infrastructure.persistence.mapper.group.GroupPersistenceMapper;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FilePersistenceMapper {
    private final UserPersistenceMapper userMapper;
    private final GroupPersistenceMapper groupMapper;

    public FileEntity toEntity(File domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from File was not found!");

        FileEntity entity = new FileEntity();
        Long domainId = domain.getId();
        if (domainId != null && domainId > 0L) {
            entity.setId(domainId);
        }
        entity.setFileName(domain.getFileName());
        entity.setPath(domain.getPath());
        entity.setUploadDate(domain.getUploadDate());
        entity.setVersion(domain.getVersion());
        entity.setAuthor(userMapper.toEntityReference(domain.getUser()));
        entity.setCode(domain.getCode());
        entity.setHash(domain.getHash());
        if (domain.getGroup() != null) {
            entity.setGroup(groupMapper.toEntityReference(domain.getGroup()));
        }
        if (domain.getReceiver() != null) {
            entity.setReceiver(userMapper.toEntityReference(domain.getReceiver()));
        }
        return entity;
    }

    public File toDomain(FileEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from File was not found!");

        File.FileBuilder builder = File.builder();
        if (entity.getGroup() != null) {
            builder.setGroup(groupMapper.toDomain(entity.getGroup()));
        }
        if (entity.getReceiver() != null) {
            builder.setReceiver(userMapper.toDomain(entity.getReceiver()));
        }
        return builder
                .setId(entity.getId())
                .setFileName(entity.getFileName())
                .setPath(entity.getPath())
                .setUploadDate(entity.getUploadDate())
                .setVersion(entity.getVersion())
                .setUser(userMapper.toDomain(entity.getAuthor()))
                .setCode(entity.getCode())
                .setHash(entity.getHash())
                .build();
    }
}
