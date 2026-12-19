package com.skulk.cms.application.dto.user;

public record UserUpdateDto(
        String name,
        String email,
        String password,
        String url
) {}
