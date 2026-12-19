package com.skulk.cms.infrastructure.persistence.jpa.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.TeacherEntity;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaTeacherRepository extends JpaRepository<@NonNull TeacherEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull TeacherEntity> {
    @Override
    @NonNull
    Optional<TeacherEntity> findById(Long id);

    @NonNull
    Optional<TeacherEntity> findByRegistration(String registration);

    @NonNull
    Optional<TeacherEntity> findByUser_Id(Long userId);

    @NonNull
    Optional<TeacherEntity> findByUserUrl(String url);
}

