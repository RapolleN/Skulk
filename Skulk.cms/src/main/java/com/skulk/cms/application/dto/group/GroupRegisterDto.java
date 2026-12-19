package com.skulk.cms.application.dto.group;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record GroupRegisterDto(
        @NotBlank(message = "Group need a TCCName.") String tccName,
        String themeTcc,
        String summary,
        LocalDate formationDate
) {
}
