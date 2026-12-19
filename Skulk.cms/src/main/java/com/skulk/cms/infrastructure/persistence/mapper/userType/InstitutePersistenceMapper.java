package com.skulk.cms.infrastructure.persistence.mapper.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.InstituteEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.userType.Institute;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InstitutePersistenceMapper {
    private final UserPersistenceMapper userMapper;

    public InstituteEntity toEntity(Institute domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Institute was not found!");

        InstituteEntity entity = new InstituteEntity();
        if (domain.getId() != null && domain.getId() > 0) {
            entity.setId(domain.getId());
        }
        entity.setUser(userMapper.toEntityReference(domain.getUserId()));
        entity.setCnpj(domain.getCnpj());
        entity.setName(domain.getName());
        entity.setOfficialAddress(domain.getOfficialAddress());
        return entity;
    }

    public List<InstituteEntity> toEntityList(List<Institute> domainList) {
        if (domainList == null) throw new DomainNotFoundException("Domain List from Institute was not found!");

        return domainList.stream().map(this::toEntity).toList();
    }

    public InstituteEntity toEntityReference(Institute domain) {
        if (domain == null || domain.getId() == null) {
            return null;
        }

        InstituteEntity entity = new InstituteEntity();
        entity.setId(domain.getId());
        return entity;
    }

    public Institute toDomain(InstituteEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Institute was not found!");

        return Institute.builder()
                .setId(entity.getId())
                .setUserId(userMapper.toDomain(entity.getUser()))
                .setCnpj(entity.getCnpj())
                .setName(entity.getName())
                .setOfficialAddress(entity.getOfficialAddress())
                .build();
    }

    public List<Institute> toDomainList(List<InstituteEntity> entityList) {
        if (entityList == null) throw new EntityNotFoundException("Entity list from Institute was not found!");

        return entityList.stream().map(this::toDomain).toList();
    }
}
