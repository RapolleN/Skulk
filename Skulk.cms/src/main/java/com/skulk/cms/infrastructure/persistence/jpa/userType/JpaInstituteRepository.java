package com.skulk.cms.infrastructure.persistence.jpa.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.InstituteEntity;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaInstituteRepository extends JpaRepository<@NonNull InstituteEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull InstituteEntity> {
    @Override
    @NonNull
    Page<@NonNull InstituteEntity> findAll(@NonNull Pageable pageable);

    @NonNull
    Optional<InstituteEntity> findByCnpj(String cnpj);

    @NonNull
    Optional<InstituteEntity> findByUser_Id(Long userId);

    @NonNull
    Optional<InstituteEntity> findByUserUrl(String url);

    @NonNull
    Optional<InstituteEntity> findByName(String name);

    @NonNull
    List<InstituteEntity> findAllByName(String name);
}
