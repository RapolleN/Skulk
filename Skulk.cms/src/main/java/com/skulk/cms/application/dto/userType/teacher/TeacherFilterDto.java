package com.skulk.cms.application.dto.userType.teacher;

import com.skulk.cms.domain.entity.User;

public record TeacherFilterDto(
        User user,
        String registration,
        String area,
        Long instituteId,
        Integer page,
        Integer size) {
}
