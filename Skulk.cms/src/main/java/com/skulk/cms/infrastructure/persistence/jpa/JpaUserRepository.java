package com.skulk.cms.infrastructure.persistence.jpa;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.domain.util.enums.UserType;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaUserRepository extends JpaRepository<@NonNull UserEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull UserEntity> {
    @Override
    @NonNull
    Page<@NonNull UserEntity> findAll(@NonNull Pageable pageable);

    @NonNull
    Optional<UserEntity> findByEmailHash(String emailHash);

    @NonNull
    Optional<UserEntity> findByUrl(String url);

    @NonNull
    Optional<UserEntity> searchAdminByEmailHash(String emailHash, UserType userType);
}
