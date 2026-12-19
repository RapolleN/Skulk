package com.skulk.cms.infrastructure.persistence.jpa;

import com.skulk.cms.infrastructure.persistence.entity.FileEntity;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaFileRepository extends JpaRepository<@NonNull FileEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull FileEntity> {
    @Override
    @NonNull
    Page<@NonNull FileEntity> findAll(@NonNull Pageable pageable);

    Optional<FileEntity> findByPath(String path);

    Optional<FileEntity> findByCode(String code);

    boolean existsByCode(String code);

    @Query("""
    SELECT f FROM FileEntity f 
    WHERE f.fileName = :fileName 
      AND ((:group IS NULL AND f.group IS NULL) OR f.group = :group) 
      AND ((:receiver IS NULL AND f.receiver IS NULL) OR f.receiver = :receiver) 
    ORDER BY f.version DESC LIMIT 1
    """)
    Optional<FileEntity> findLatestByFileNameAndTarget(
            @Param("fileName") String fileName,
            @Param("group") GroupEntity group,
            @Param("receiver") UserEntity receiver
    );

    @Query("""
    SELECT f.version FROM FileEntity f
        WHERE f.code = :code
    """)
    List<Integer> findAllVersionsByCode(@Param("code") String code);

    Optional<FileEntity> findByCodeAndVersion(@NotBlank(message = "To get versions you must insert a file code.") String code, Integer version);
}
