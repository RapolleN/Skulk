package com.skulk.cms.infrastructure.persistence.entity.userType;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "teacher")
public class TeacherEntity {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "user_id", nullable = false, unique = true)
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "registration", nullable = false)
    private String registration;

    @Column(name = "area", nullable = false)
    private String area;

    @ManyToOne
    @JoinColumn(name = "institute_id")
    private InstituteEntity institute;
}
