package com.skulk.cms.infrastructure.persistence.jpa.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.StudentEntity;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaStudentRepository extends JpaRepository<@NonNull StudentEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull StudentEntity> {
    @Override
    @NonNull
    Optional<StudentEntity> findById(@org.jspecify.annotations.NonNull Long id);

    @NonNull
    Optional<StudentEntity> findByRa(String ra);

    @NonNull
    Optional<StudentEntity> findByUser_Id(Long userId);

    @NonNull
    Optional<StudentEntity> findByUserUrl(String url);
}
