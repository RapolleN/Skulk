package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.userType.StudentEntity;
import com.skulk.cms.infrastructure.persistence.jpa.userType.JpaStudentRepository;
import com.skulk.cms.infrastructure.persistence.mapper.userType.StudentPersistenceMapper;
import com.skulk.cms.application.dto.userType.student.StudentFilterDto;
import com.skulk.cms.domain.entity.userType.Student;
import com.skulk.cms.domain.repository.userType.StudentRepository;
import com.skulk.cms.infrastructure.persistence.specification.userType.StudentSpecification;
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
public class StudentPersistenceAdapter implements StudentRepository {
    private final JpaStudentRepository jpaRepository;
    private final StudentPersistenceMapper mapper;

    @Override
    @Transactional
    public Student save(Student student) {
        StudentEntity entity  = mapper.toEntity(student);
        StudentEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findByRa(String ra) {
        return jpaRepository.findByRa(ra).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findByUserId(Long userId) {
        return jpaRepository.findByUser_Id(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findByUserUrl(String url) {
        return jpaRepository.findByUserUrl(url).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull Student> findAll(StudentFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull StudentEntity> specification = StudentSpecification.withFilter(filterDto);

        return  jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
