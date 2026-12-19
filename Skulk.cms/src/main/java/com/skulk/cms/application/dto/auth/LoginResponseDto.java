package com.skulk.cms.application.dto.auth;

public record LoginResponseDto(
        String token,
        String message) {
}
