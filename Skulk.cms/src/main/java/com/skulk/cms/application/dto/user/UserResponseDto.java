package com.skulk.cms.application.dto.user;

import com.skulk.cms.domain.util.enums.UserType;

public record UserResponseDto(
        Long id,
        String name,
        String email,
        String imagePath,
        UserType userType,
        String url
) {
}
