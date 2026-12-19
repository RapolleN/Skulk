package com.skulk.cms.application.dto.group;

import jakarta.validation.constraints.NotNull;

public record SendInviteDto(
        @NotNull(message = "Needs a groupCode") String groupCode,
        @NotNull(message = "Needs a userUrl") String userUrl
) {
}
