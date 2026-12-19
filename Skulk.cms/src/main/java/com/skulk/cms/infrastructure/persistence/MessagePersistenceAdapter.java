
package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.MessageEntity;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.infrastructure.persistence.jpa.JpaMessageRepository;
import com.skulk.cms.infrastructure.persistence.mapper.MessagePersistenceMapper;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.Message;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.repository.MessageRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MessagePersistenceAdapter implements MessageRepository {
    private final JpaMessageRepository jpaRepository;
    private final MessagePersistenceMapper mapper;
    private final UserPersistenceMapper userMapper;

    @Override
    @Transactional
    public Message save(Message message) {
        MessageEntity entity = mapper.toEntity(message);
        MessageEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    /**
     * A porta de domínio mantém a assinatura de 4 usuários, mas a conversa é sempre
     * o par (sender1, recipient1) nos dois sentidos; sender2/recipient2 são o par espelhado.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Message> findBySenderAndRecipientOrSenderAndRecipientOrderBySentDateDesc(
            User sender1, User recipient1, User sender2, User recipient2) {

        UserEntity a = userMapper.toEntityReference(sender1);
        UserEntity b = userMapper.toEntityReference(recipient1);

        return jpaRepository.findConversation(a, b)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Slice<@NonNull Message> findBySenderAndRecipientOrSenderAndRecipient(
            User sender1, User recipient1, User sender2, User recipient2, Pageable pageable) {

        UserEntity a = userMapper.toEntityReference(sender1);
        UserEntity b = userMapper.toEntityReference(recipient1);

        Slice<@NonNull MessageEntity> entitySlice = jpaRepository.findConversation(a, b, pageable);

        return entitySlice.map(mapper::toDomain);
    }
}
 