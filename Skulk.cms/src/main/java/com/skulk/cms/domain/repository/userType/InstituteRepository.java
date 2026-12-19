package com.skulk.cms.domain.repository.userType;

import com.skulk.cms.application.dto.userType.institute.InstituteFilterDto;
import com.skulk.cms.domain.entity.userType.Institute;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface InstituteRepository {
    Institute save(Institute institute);

    Optional<Institute> findById(Long id);

    Optional<Institute> findByCnpj(String cnpj);

    Optional<Institute> findByUserId(Long userId);

    void deleteById(Long id);

    Page<@NonNull Institute> findAll(InstituteFilterDto filterDto);

    Optional<Institute> findByUserUrl(String url);

    Optional<Institute> findByName(String name);

    List<Institute> findAllByName(String name);
}
