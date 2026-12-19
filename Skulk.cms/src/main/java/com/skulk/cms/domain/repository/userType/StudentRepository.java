package com.skulk.cms.domain.repository.userType;

import com.skulk.cms.application.dto.userType.student.StudentFilterDto;
import com.skulk.cms.domain.entity.userType.Student;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    Student save(Student student);

    Optional<Student> findById(Long id);

    Optional<Student> findByRa(String ra);

    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByUserUrl(String url);

    void deleteById(Long id);

    Page<@NonNull Student> findAll(StudentFilterDto filterDto);
}
