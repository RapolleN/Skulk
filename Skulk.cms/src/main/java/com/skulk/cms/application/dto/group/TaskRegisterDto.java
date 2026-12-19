package com.skulk.cms.application.dto.group;

import jakarta.validation.constraints.NotBlank;

public record TaskRegisterDto(
        @NotBlank(message = "Needs a task") String task,
        @NotBlank(message = "Needs a userUrl") String userUrl,
        @NotBlank(message = "Needs a groupCode") String groupCode
) {
}
