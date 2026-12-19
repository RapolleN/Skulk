package com.skulk.cms.application.dto.group;

import com.skulk.cms.domain.util.enums.NoteColors;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NoteRegisterDto(
        @NotBlank(message = "Needs a message") String message,
        @NotNull(message = "Needs a color") NoteColors color,
        @NotBlank(message = "Needs a userUrl") String userUrl,
        @NotBlank(message = "Needs a groupCode") String groupCode
) {
}
