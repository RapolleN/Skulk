package com.skulk.cms.application.dto.user;

import com.skulk.cms.domain.util.enums.UserType;

public record UserFilterDto(
        String name,
        String email,
        UserType userType,
        String url,
        Integer page,
        Integer size) {
}
