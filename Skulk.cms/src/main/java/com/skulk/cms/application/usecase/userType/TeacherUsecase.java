package com.skulk.cms.application.usecase.userType;

import com.skulk.cms.infrastructure.persistence.TeacherPersistenceAdapter;
import com.skulk.cms.application.dto.userType.teacher.TeacherFilterDto;
import com.skulk.cms.application.dto.userType.teacher.TeacherRegisterDto;
import com.skulk.cms.application.dto.userType.teacher.TeacherUpdateDto;
import com.skulk.cms.domain.entity.userType.Teacher;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TeacherUsecase {
    private final TeacherPersistenceAdapter adapter;

    @Transactional(readOnly = true)
    public Teacher searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Teacher not found with this id!"));
    }

    @Transactional(readOnly = true)
    public Teacher searchByRegistration(String registration) {
        return adapter.findByRegistration(registration).orElseThrow(() -> new EntityNotFoundException("Teacher not found with this registration!"));
    }

    @Transactional(readOnly = true)
    public Teacher searchByUserId(Long userId) {
        return adapter.findByUserId(userId).orElseThrow(() -> new EntityNotFoundException("Teacher not found with this User!"));
    }

    @Transactional(readOnly = true)
    public Page<@NonNull Teacher> searchWithFilter(TeacherFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional
    public Teacher save(TeacherRegisterDto registerDto) {
        Teacher teacher = Teacher.builder()
                .setUserId(registerDto.user())
                .setRegistration(registerDto.registration())
                .setArea(registerDto.area())
                .build();

        return adapter.save(teacher);
    }

    @Transactional
    public Teacher update(TeacherUpdateDto updateDto) {
        Teacher teacher = adapter.findById(updateDto.id()).orElseThrow(() -> new EntityNotFoundException("Teacher was not found with this id!"));

        Teacher.TeacherBuilder teacherBuilder = teacher.toBuilder();

        if (StringUtils.hasText(updateDto.registration())) {
            teacherBuilder.setRegistration(updateDto.registration());
        }

        if (StringUtils.hasText(updateDto.area())) {
            teacherBuilder.setArea(updateDto.area());
        }

        return adapter.save(teacherBuilder.build());
    }

    @Transactional
    public void deleteById(Long id) {
        if (adapter.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Teacher not found with this id!");
        }
        adapter.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Teacher searchByUserUrl(String url) {
        return adapter.findByUserUrl(url).orElseThrow(() -> new EntityNotFoundException("Teacher was not found with this url!"));
    }
}
