package com.skulk.cms.application.dto.userType.institute;

import com.skulk.cms.domain.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InstituteRegisterDto(
        @NotNull(message = "User can't be null") User user,
        @NotBlank(message = "CNPJ must be inserted") String cnpj,
        @NotBlank(message = "Unit Name must be inserted") String unitName,
        @NotBlank(message = "Official Address must be inserted") String officialAddress) {
}
