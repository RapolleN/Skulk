package com.skulk.cms.application.dto.userType.teacher;

public record TeacherUpdateDto(
        Long id,
        String registration,
        String area,
        String instituteName
) {
}
