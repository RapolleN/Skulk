package com.skulk.cms.infrastructure.persistence.mapper.group;

import com.skulk.cms.infrastructure.persistence.entity.group.TaskEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.group.Task;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskPersistenceMapper {
    private final UserPersistenceMapper userMapper;
    private final GroupPersistenceMapper groupMapper;

    public TaskPersistenceMapper(UserPersistenceMapper userMapper, GroupPersistenceMapper groupMapper) {
        this.groupMapper = groupMapper;
        this.userMapper = userMapper;
    }

    public TaskEntity toEntity(Task domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Task was not found!");

        TaskEntity entity = new TaskEntity();
        if (domain.getId() != null && domain.getId() > 0) {
            entity.setId(domain.getId());
        }

        entity.setTask(domain.getTask());
        entity.setCreateDate(domain.getCreateDate());
        entity.setCreateTime(domain.getCreateTime());
        entity.setUser(userMapper.toEntity(domain.getUser()));
        entity.setGroup(groupMapper.toEntity(domain.getGroup()));
        entity.setGroupCode(domain.getGroupCode());
        entity.setStatus(domain.getStatus());
        return entity;
    }

    public List<TaskEntity> toEntityList(List<Task> domainList) {
        if (domainList == null) throw new DomainNotFoundException("Domain List from Task was not found!");

        return domainList.stream().map(this::toEntity).toList();
    }

    public Task toDomain(TaskEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Task was not found!");

        return Task.builder()
                .setId(entity.getId())
                .setTask(entity.getTask())
                .setCreateDate(entity.getCreateDate())
                .setCreateTime(entity.getCreateTime())
                .setUser(userMapper.toDomain(entity.getUser()))
                .setGroup(groupMapper.toDomain(entity.getGroup()))
                .setGroupCode(entity.getGroupCode())
                .setStatus(entity.getStatus())
                .build();
    }

    public List<Task> toDomainList(List<TaskEntity> entityList) {
        if (entityList == null) throw new EntityNotFoundException("Entity list from TaskEntity was not found!");

        return entityList.stream().map(this::toDomain).toList();
    }
}
