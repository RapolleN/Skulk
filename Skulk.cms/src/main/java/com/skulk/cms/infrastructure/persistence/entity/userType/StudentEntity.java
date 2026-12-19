package com.skulk.cms.infrastructure.persistence.entity.userType;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.domain.util.enums.StudentPeriod;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "student")
public class StudentEntity {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "user_id", nullable = false, unique = true)
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "ra", unique = true, nullable = false, length = 15)
    private String ra;

    @Column(name = "course", length = 100, nullable = false)
    private String course;

    @Column(name = "period", length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    private StudentPeriod period;

    @ManyToOne
    @JoinColumn(name = "institute_id")
    private InstituteEntity instituteEntity;
}
