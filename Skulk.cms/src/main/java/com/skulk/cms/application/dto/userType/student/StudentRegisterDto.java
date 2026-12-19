package com.skulk.cms.application.dto.userType.student;

import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.StudentPeriod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentRegisterDto(
        @NotNull(message = "Student needs a user.") User user,
        @NotBlank(message = "Student needs a RA.") String ra,
        @NotBlank(message = "Student needs a course.") String course,
        @NotNull(message = "Student needs a period.") StudentPeriod period,
        Long instituteId
) {
}
