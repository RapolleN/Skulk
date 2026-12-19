package com.skulk.cms.domain.repository;

import com.skulk.cms.domain.entity.Message;
import com.skulk.cms.domain.entity.User;
import lombok.NonNull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.List;

public interface MessageRepository {
    Message save(Message message);

    List<Message> findBySenderAndRecipientOrSenderAndRecipientOrderBySentDateDesc(
            User sender1, User recipient1,
            User sender2, User recipient2
    );

    Slice<@NonNull Message> findBySenderAndRecipientOrSenderAndRecipient(
            User sender1, User recipient1,
            User sender2, User recipient2,
            Pageable pageable
    );
}
