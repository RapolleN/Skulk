package com.skulk.cms.infrastructure.persistence.entity.group;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.domain.util.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "task")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Data
public class TaskEntity {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "task", nullable = false)
    private String task;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TaskStatus status = TaskStatus.UNMARKED;

    @PrePersist
    public void prePersist() {
        this.createDate = LocalDate.now();
        this.createTime = LocalTime.now();
        this.status = TaskStatus.UNMARKED;
    }
}