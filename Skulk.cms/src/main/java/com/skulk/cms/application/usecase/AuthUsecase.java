package com.skulk.cms.application.usecase;

import com.skulk.cms.application.dto.auth.SubscribeRegisterDto;
import com.skulk.cms.application.dto.userType.institute.InstituteRegisterDto;
import com.skulk.cms.application.dto.userType.student.StudentRegisterDto;
import com.skulk.cms.application.dto.userType.teacher.TeacherRegisterDto;
import com.skulk.cms.application.usecase.userType.InstituteUsecase;
import com.skulk.cms.application.usecase.userType.StudentUsecase;
import com.skulk.cms.application.usecase.userType.TeacherUsecase;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.userType.Institute;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthUsecase {
    private final UserUsecase userUsecase;
    private final StudentUsecase studentUsecase;
    private final TeacherUsecase teacherUsecase;
    private final InstituteUsecase instituteUsecase;

    @Transactional
    public User subscribe(SubscribeRegisterDto registerDto) {
        User savedUser = userUsecase.save(registerDto.userRegisterDto());

        switch (registerDto.userRegisterDto().userType()) {
            case STUDENT -> {
                if (registerDto.studentRegisterDto() == null) {
                    throw new IllegalArgumentException("Student details must be provided.");
                }

                Long instituteId = null;
                if (registerDto.studentRegisterDto().instituteId() != null) {
                    Institute institute = instituteUsecase.searchOrFail(registerDto.studentRegisterDto().instituteId());
                    instituteId = institute.getId();
                }
                var studentDto = new StudentRegisterDto(
                        savedUser,
                        registerDto.studentRegisterDto().ra(),
                        registerDto.studentRegisterDto().course(),
                        registerDto.studentRegisterDto().period(),
                        instituteId
                );
                studentUsecase.save(studentDto);
            }
            case TEACHER -> {
                if (registerDto.teacherRegisterDto() == null) {
                    throw new IllegalArgumentException("Teacher details must be provided.");
                }

                Long instituteId = null;
                if (registerDto.teacherRegisterDto().instituteId() != null) {
                    Institute institute = instituteUsecase.searchOrFail(registerDto.teacherRegisterDto().instituteId());
                    instituteId = institute.getId();
                }
                var teacherDto = new TeacherRegisterDto(
                        savedUser,
                        registerDto.teacherRegisterDto().registration(),
                        registerDto.teacherRegisterDto().area(),
                        instituteId
                );
                teacherUsecase.save(teacherDto);
            }
            case INSTITUTE -> {
                if (registerDto.instituteRegisterDto() == null) {
                    throw new IllegalArgumentException("Institute details must be provided.");
                }
                var instituteDto = new InstituteRegisterDto(
                        savedUser,
                        registerDto.instituteRegisterDto().cnpj(),
                        registerDto.instituteRegisterDto().unitName(),
                        registerDto.instituteRegisterDto().officialAddress()
                );
                instituteUsecase.save(instituteDto);
            }
            case ADMIN -> {}
            default -> throw new IllegalArgumentException("Invalid register details.");
        }
        return savedUser;
    }


}
