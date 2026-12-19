package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupInviteEntity;
import com.skulk.cms.infrastructure.persistence.jpa.group.JpaGroupInviteRepository;
import com.skulk.cms.infrastructure.persistence.mapper.group.GroupInvitePersistenceMapper;
import com.skulk.cms.application.dto.group.InviteFilterDto;
import com.skulk.cms.domain.entity.group.GroupInvite;
import com.skulk.cms.domain.repository.group.GroupInviteRepository;
import com.skulk.cms.domain.util.enums.InviteStatus;
import com.skulk.cms.infrastructure.persistence.specification.GroupInviteSpecification;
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
public class GroupInvitePersistenceAdapter implements GroupInviteRepository {
    private final JpaGroupInviteRepository jpaRepository;
    private final GroupInvitePersistenceMapper mapper;
    
    @Override
    @Transactional
    public GroupInvite save(GroupInvite invite) {
        GroupInviteEntity entity = mapper.toEntity(invite);
        GroupInviteEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<GroupInvite> findById(Long id) { return jpaRepository.findById(id).map(mapper::toDomain); }

    @Override
    @Transactional(readOnly = true)
    public List<@NonNull GroupInvite> findAllPendingByUserUrl(String url, InviteStatus status) {
        return jpaRepository.findAllPendingByUserUrl(url, status);
    }
    
    @Override
    public void deleteById(Long id) { jpaRepository.deleteById(id); }
    
    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull GroupInvite> findAll(InviteFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull GroupInviteEntity> specification = GroupInviteSpecification.withFilter(filterDto);
        
        return jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }
}
