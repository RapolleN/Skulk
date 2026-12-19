package com.skulk.cms.infrastructure.persistence.entity.group;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.domain.util.enums.NoteColors;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "note")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Data
public class NoteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "color", nullable = false)
    @Enumerated(EnumType.STRING)
    private NoteColors color;

    @Column(name = "create_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate createDate;

    @Column(name = "create_time")
    @JsonFormat(pattern = "HH:mm", lenient = OptBoolean.TRUE)
    private LocalTime createTime;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private GroupEntity group;

    @Column(name = "group_code", nullable = false)
    private String groupCode;

    @PrePersist
    public void prePersist() {
        this.createDate = LocalDate.now();
        this.createTime = LocalTime.now();
    }
}
