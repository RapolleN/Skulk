package com.skulk.cms.application.dto.user;

import jakarta.validation.constraints.NotBlank;

public record UserLoginDto(@NotBlank(message = "An email address must be entered.") String email, @NotBlank(message = "A password  must be entered.") String password) {
}
