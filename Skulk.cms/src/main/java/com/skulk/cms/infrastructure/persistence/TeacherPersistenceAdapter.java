package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.userType.TeacherEntity;
import com.skulk.cms.infrastructure.persistence.jpa.userType.JpaTeacherRepository;
import com.skulk.cms.infrastructure.persistence.mapper.userType.TeacherPersistenceMapper;
import com.skulk.cms.application.dto.userType.teacher.TeacherFilterDto;
import com.skulk.cms.domain.entity.userType.Teacher;
import com.skulk.cms.domain.repository.userType.TeacherRepository;
import com.skulk.cms.infrastructure.persistence.specification.userType.TeacherSpecification;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TeacherPersistenceAdapter implements TeacherRepository {
    private final JpaTeacherRepository jpaRepository;
    private final TeacherPersistenceMapper mapper;

    @Override
    @Transactional
    public Teacher save(Teacher teacher) {
        TeacherEntity entity = mapper.toEntity(teacher);
        TeacherEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> findByRegistration(String registration) {
        return jpaRepository.findByRegistration(registration).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> findByUserId(Long userId) {
        return jpaRepository.findByUser_Id(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull Teacher> findAll(TeacherFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull TeacherEntity> specification = TeacherSpecification.withFilter(filterDto);

        return jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }

    @Override
    public void  deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    public Optional<Teacher> findByUserUrl(String url) {
        return jpaRepository.findByUserUrl(url).map(mapper::toDomain);
    }
}
