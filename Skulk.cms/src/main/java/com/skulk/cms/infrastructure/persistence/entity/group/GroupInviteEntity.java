package com.skulk.cms.infrastructure.persistence.entity.group;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.domain.util.enums.InviteStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@Entity
@Table(name = "group_invite")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GroupInviteEntity {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private GroupEntity group;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InviteStatus status;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();
}
