
package com.skulk.cms.infrastructure.persistence.jpa;

import com.skulk.cms.infrastructure.persistence.entity.MessageEntity;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import lombok.NonNull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaMessageRepository extends JpaRepository<@NonNull MessageEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull MessageEntity> {

    @Query("""
            select m from MessageEntity m
            where (m.sender = :a and m.recipient = :b)
               or (m.sender = :b and m.recipient = :a)
            order by m.sentAt desc
            """)
    List<MessageEntity> findConversation(@Param("a") UserEntity a, @Param("b") UserEntity b);

    @Query("""
            select m from MessageEntity m
            where (m.sender = :a and m.recipient = :b)
               or (m.sender = :b and m.recipient = :a)
            """)
    Slice<@NonNull MessageEntity> findConversation(
            @Param("a") UserEntity a,
            @Param("b") UserEntity b,
            Pageable pageable
    );
}
 