package com.skulk.cms.domain.repository.userType;

import com.skulk.cms.application.dto.userType.teacher.TeacherFilterDto;
import com.skulk.cms.domain.entity.userType.Teacher;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface TeacherRepository {
    Teacher save(Teacher teacher);

    Optional<Teacher> findById(Long id);

    Optional<Teacher> findByRegistration(String registration);

    Optional<Teacher> findByUserId(Long userId);

    void deleteById(Long id);

    Page<@NonNull Teacher> findAll(TeacherFilterDto filterDto);

    Optional<Teacher> findByUserUrl(String url);
}
