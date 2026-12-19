package com.skulk.cms.infrastructure.persistence.mapper.group;

import com.skulk.cms.infrastructure.persistence.entity.group.NoteEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.group.Note;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Getter
public class NotePersistenceMapper {
    private final GroupPersistenceMapper groupMapper;
    private final UserPersistenceMapper userMapper;

    public NotePersistenceMapper(GroupPersistenceMapper groupMapper, UserPersistenceMapper userMapper) {
        this.groupMapper = groupMapper;
        this.userMapper = userMapper;
    }

    public NoteEntity toEntity(Note domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Note was not found!");

        NoteEntity entity = new NoteEntity();
        entity.setId(domain.getId());
        entity.setMessage(domain.getMessage());
        entity.setColor(domain.getColor());
        entity.setCreateDate(domain.getCreateDate());
        entity.setCreateTime(domain.getCreateTime());
        entity.setGroup(groupMapper.toEntity(domain.getGroup()));
        entity.setGroupCode(domain.getGroupCode());
        entity.setUser(userMapper.toEntity(domain.getUser()));
        return entity;
    }

    public List<NoteEntity> toEntityList(List<Note> domainList) {
        if (domainList == null) throw new DomainNotFoundException("Domain List from Note was not found!");

        return domainList.stream().map(this::toEntity).toList();
    }

    public Note toDomain(NoteEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Note was not found!");

        return Note.builder()
                .setId(entity.getId())
                .setMessage(entity.getMessage())
                .setColor(entity.getColor())
                .setCreateDate(entity.getCreateDate())
                .setCreateTime(entity.getCreateTime())
                .setGroup(groupMapper.toDomain(entity.getGroup()))
                .setGroupCode(entity.getGroupCode())
                .setUser(userMapper.toDomain(entity.getUser()))
                .build();
    }

    public List<Note> toDomainList(List<NoteEntity> entityList) {
        if (entityList == null) throw new EntityNotFoundException("Entity list from Note was not found!");

        return entityList.stream().map(this::toDomain).toList();
    }
}
