package com.skulk.cms.infrastructure.persistence.mapper.group;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupInviteEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.group.GroupInvite;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class GroupInvitePersistenceMapper {
    private final GroupPersistenceMapper groupMapper;
    private final UserPersistenceMapper userMapper;

    public GroupInvitePersistenceMapper(GroupPersistenceMapper groupMapper, UserPersistenceMapper userMapper) {
        this.groupMapper = groupMapper;
        this.userMapper = userMapper;
    }

    public GroupInviteEntity toEntity(GroupInvite domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from GroupInvite was not found!");

        GroupInviteEntity entity = new GroupInviteEntity();
        if (domain.getId() != null && domain.getId() > 0) {
            entity.setId(domain.getId());
        }
        entity.setGroup(groupMapper.toEntity(domain.getGroup()));
        entity.setUser(userMapper.toEntity(domain.getUser()));
        entity.setStatus(domain.getStatus());
        entity.setCreatedAt(domain.getCreatedAt());
        return entity;
    }

    public GroupInvite toDomain(GroupInviteEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from GRoupInvite was not found!");

        return GroupInvite.builder()
                .setId(entity.getId())
                .setGroup(groupMapper.toDomain(entity.getGroup()))
                .setUser(userMapper.toDomain(entity.getUser()))
                .setStatus(entity.getStatus())
                .build();
    }
}
