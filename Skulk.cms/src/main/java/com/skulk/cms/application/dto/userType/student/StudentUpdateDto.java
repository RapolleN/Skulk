package com.skulk.cms.application.dto.userType.student;

import com.skulk.cms.domain.util.enums.StudentPeriod;

public record StudentUpdateDto(
        Long id,
        String ra,
        String course,
        StudentPeriod period,
        String instituteName
) {
}
