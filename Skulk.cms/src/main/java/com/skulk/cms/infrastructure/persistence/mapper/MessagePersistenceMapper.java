package com.skulk.cms.infrastructure.persistence.mapper;

import com.skulk.cms.infrastructure.persistence.entity.MessageEntity;
import com.skulk.cms.infrastructure.persistence.mapper.group.GroupPersistenceMapper;
import com.skulk.cms.domain.entity.Message;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessagePersistenceMapper {
    private final UserPersistenceMapper userMapper;
    private final GroupPersistenceMapper groupMapper;

    public MessageEntity toEntity(Message domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Message was not found!");

        MessageEntity entity = new MessageEntity();
        entity.setId(domain.getId());
        entity.setContent(domain.getContent());
        entity.setSender(userMapper.toEntityReference(domain.getSender()));
        entity.setRecipient(userMapper.toEntityReference(domain.getRecipient()));
        entity.setSentAt(domain.getSentAt());
        entity.setGroup(groupMapper.toEntity(domain.getGroup()));
        entity.setChannelType(domain.getChannelType());
        return entity;
    }

    public Message toDomain(MessageEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Message was not found!");

        return Message.builder()
                .setId(entity.getId())
                .setContent(entity.getContent())
                .setSender(userMapper.toDomain(entity.getSender()))
                .setRecipient(entity.getRecipient() != null ? userMapper.toDomain(entity.getRecipient()) : null)
                .setSentAt(entity.getSentAt())
                .setGroup(groupMapper.toDomain(entity.getGroup()))
                .setChannelType(entity.getChannelType())
                .build();
    }
}
