package com.skulk.cms.application.dto.user;

import com.skulk.cms.domain.util.enums.UserType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRegisterDto(
        @NotBlank(message = "A name must be entered.") String name,
        @NotBlank(message = "An email address must be entered.") String email,
        @NotBlank(message = "A password must be entered.") String password,
        @NotNull(message = "A user type must be entered.") UserType userType
) {
}
