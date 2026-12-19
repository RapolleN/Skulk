package com.skulk.cms.application.dto.userType.student;

import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.StudentPeriod;

public record StudentFilterDto(
        User user,
        String ra,
        String course,
        StudentPeriod period,
        Long instituteId,
        Integer page,
        Integer size) {
}
