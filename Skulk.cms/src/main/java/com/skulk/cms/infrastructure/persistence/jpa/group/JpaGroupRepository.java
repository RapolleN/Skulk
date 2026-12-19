package com.skulk.cms.infrastructure.persistence.jpa.group;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import jakarta.annotation.Nonnull;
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
public interface JpaGroupRepository extends JpaRepository<@NonNull GroupEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull GroupEntity> {
    @Override
    @NonNull
    Page<@NonNull GroupEntity> findAll(@NonNull Pageable pageable);

    @NonNull
    Optional<@NonNull GroupEntity> findByTccUrl(@NonNull String tccUrl);

    @Nonnull
    Optional<GroupEntity> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByTccUrl(String tccUrl);

    @Nonnull
    @Query("""
        SELECT DISTINCT g FROM GroupEntity g
        LEFT JOIN g.members m
        WHERE m.url = :url
    """)
    List<GroupEntity> findAllByUserUrl(@Param("url") String url);
}
