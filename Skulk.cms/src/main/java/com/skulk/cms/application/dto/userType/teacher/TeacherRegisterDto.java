package com.skulk.cms.application.dto.userType.teacher;

import com.skulk.cms.domain.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TeacherRegisterDto(
        @NotNull(message = "Teacher needs a user.") User user,
        @NotBlank(message = "Teacher needs a registration.") String registration,
        @NotBlank(message = "Teacher needs a area.") String area,
        Long instituteId
) {
}
