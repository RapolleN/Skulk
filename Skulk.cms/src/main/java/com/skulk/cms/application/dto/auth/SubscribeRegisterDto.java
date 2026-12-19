package com.skulk.cms.application.dto.auth;

import com.skulk.cms.application.dto.user.UserRegisterDto;
import com.skulk.cms.application.dto.userType.institute.InstituteRegisterDto;
import com.skulk.cms.application.dto.userType.student.StudentRegisterDto;
import com.skulk.cms.application.dto.userType.teacher.TeacherRegisterDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record SubscribeRegisterDto(
        @NotNull(message = "UserRegisterDto was required!")
        @Valid
        UserRegisterDto userRegisterDto,

        @Valid StudentRegisterDto studentRegisterDto,
        @Valid TeacherRegisterDto teacherRegisterDto,
        @Valid InstituteRegisterDto instituteRegisterDto
) {
}
