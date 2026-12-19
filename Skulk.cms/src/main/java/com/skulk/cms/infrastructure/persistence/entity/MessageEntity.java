package com.skulk.cms.infrastructure.persistence.entity;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.domain.util.enums.ChannelType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@Entity
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Data
@Table(name = "message")
public class MessageEntity {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private long id;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "sent_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private Instant sentAt;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private UserEntity sender;

    @ManyToOne
    @JoinColumn(name = "recipient_id")
    private UserEntity recipient;

    // Preenchido só nas mensagens de grupo (recipient fica nulo). Nulo nas conversas privadas.
    // SUPOSIÇÃO: GroupEntity está neste mesmo pacote (adapter.persistence.entity).
    @ManyToOne
    @JoinColumn(name = "group_id")
    private GroupEntity group;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel_type", nullable = false, length = 50)
    private ChannelType channelType = ChannelType.PRIVATE;

    @PrePersist
    protected void onCreate() {
        this.sentAt = Instant.now();
    }
}