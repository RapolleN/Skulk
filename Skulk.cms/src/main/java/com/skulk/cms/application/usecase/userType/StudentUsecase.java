package com.skulk.cms.application.usecase.userType;

import com.skulk.cms.infrastructure.persistence.InstitutePersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.StudentPersistenceAdapter;
import com.skulk.cms.application.dto.userType.student.StudentFilterDto;
import com.skulk.cms.application.dto.userType.student.StudentRegisterDto;
import com.skulk.cms.application.dto.userType.student.StudentUpdateDto;
import com.skulk.cms.domain.entity.userType.Institute;
import com.skulk.cms.domain.entity.userType.Student;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class StudentUsecase {
    private final StudentPersistenceAdapter adapter;
    private final InstitutePersistenceAdapter instituteAdapter;

    @Transactional(readOnly = true)
    public Student searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Student not found with this id!"));
    }

    @Transactional(readOnly = true)
    public Student searchByRa(String ra) {
        return adapter.findByRa(ra).orElseThrow(() -> new EntityNotFoundException("Student not found with this RA!"));
    }

    @Transactional(readOnly = true)
    public Student searchByUserId(Long userId) {
        return adapter.findByUserId(userId).orElseThrow(() -> new EntityNotFoundException("Student not found with this User!"));
    }

    @Transactional(readOnly = true)
    public Student searchByUserUrl(String url) {
        return adapter.findByUserUrl(url).orElseThrow(() -> new EntityNotFoundException("Student not found with this url!"));
    }

    @Transactional(readOnly = true)
    public Page<@NonNull Student> searchWithFilter(StudentFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional
    public Student save(StudentRegisterDto inputDto) {
        Student student = Student.builder()
                .setUserId(inputDto.user())
                .setRa(inputDto.ra())
                .setCourse(inputDto.course())
                .setPeriod(inputDto.period())
                .build();

        return adapter.save(student);
    }

    @Transactional
    public Student update(StudentUpdateDto updateDto) {
        Student student = adapter.findById(updateDto.id()).orElseThrow(() -> new EntityNotFoundException("Student not found with this id!"));
        Institute institute = instituteAdapter.findByName(updateDto.instituteName()).orElseThrow(() -> new EntityNotFoundException("Institute was not found with this name"));

        Student.StudentBuilder studentBuilder = student.toBuilder();

        if (StringUtils.hasText(updateDto.ra())) {
            studentBuilder.setRa(updateDto.ra());
        }

        if (StringUtils.hasText(updateDto.course())) {
            studentBuilder.setCourse(updateDto.course());
        }

        if (updateDto.period() != null) {
            studentBuilder.setPeriod(updateDto.period());
        }

        if (StringUtils.hasText(updateDto.instituteName())) {
            studentBuilder.setInstitute(institute);
        }

        return adapter.save(studentBuilder.build());
    }

    @Transactional
    public void deleteById(Long id) {
        if (adapter.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Student not found with this id!");
        }
        adapter.deleteById(id);
    }
}
