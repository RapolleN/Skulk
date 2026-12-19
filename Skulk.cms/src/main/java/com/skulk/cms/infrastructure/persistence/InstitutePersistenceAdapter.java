package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.userType.InstituteEntity;
import com.skulk.cms.infrastructure.persistence.jpa.userType.JpaInstituteRepository;
import com.skulk.cms.infrastructure.persistence.mapper.userType.InstitutePersistenceMapper;
import com.skulk.cms.application.dto.userType.institute.InstituteFilterDto;
import com.skulk.cms.domain.entity.userType.Institute;
import com.skulk.cms.domain.repository.userType.InstituteRepository;
import com.skulk.cms.infrastructure.persistence.specification.userType.InstituteSpecification;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class InstitutePersistenceAdapter implements InstituteRepository {
    private final JpaInstituteRepository jpaRepository;
    private final InstitutePersistenceMapper mapper;

    @Override
    @Transactional
    public Institute save(Institute institute) {
        InstituteEntity entity = mapper.toEntity(institute);
        InstituteEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Institute> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Institute> findByName(String name) { return jpaRepository.findByName(name).map(mapper::toDomain); }

    @Override
    @Transactional(readOnly = true)
    public List<Institute> findAllByName(String name) { return mapper.toDomainList(jpaRepository.findAllByName(name)); }

    @Override
    @Transactional(readOnly = true)
    public Optional<Institute> findByCnpj(String cnpj) {
        return jpaRepository.findByCnpj(cnpj).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Institute> findByUserId(Long userId) {
        return jpaRepository.findByUser_Id(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Institute> findByUserUrl(String url) {
        return jpaRepository.findByUserUrl(url).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull Institute> findAll(InstituteFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull InstituteEntity> specification = InstituteSpecification.withFilter(filterDto);

        return jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }

    @Override
    public  void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
