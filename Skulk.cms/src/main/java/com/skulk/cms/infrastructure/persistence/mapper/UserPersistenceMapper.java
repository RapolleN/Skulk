package com.skulk.cms.infrastructure.persistence.mapper;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {
    public UserEntity toEntity(User domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from User was not found!");

        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmailEncrypted(domain.getEmailEncrypted());
        entity.setEmailHash(domain.getEmailHash());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setUserType(domain.getUserType());
        entity.setImagePath(domain.getImagePath());
        entity.setUrl(domain.getUrl());

        return entity;
    }

    public UserEntity toEntityReference(User domain) {
        if (domain == null) {
            return null;
        }
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        return entity;
    }

    public User toDomain(UserEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from User not found!");
        return User.builder()
                .setId(entity.getId())
                .setName(entity.getName())
                .setEmailEncrypted(entity.getEmailEncrypted())
                .setEmailHash(entity.getEmailHash())
                .setPasswordHash(entity.getPasswordHash())
                .setUserType(entity.getUserType())
                .setImagePath(entity.getImagePath())
                .setUrl(entity.getUrl())
                .build();
    }
}
