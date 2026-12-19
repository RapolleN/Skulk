package com.skulk.cms.infrastructure.persistence.entity.userType;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "institute")
public class InstituteEntity {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "user_id", nullable = false, unique = true)
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "cnpj", nullable = false, length = 14, unique = true)
    private String cnpj;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "official_address", nullable = false, unique = true)
    private String officialAddress;
}
