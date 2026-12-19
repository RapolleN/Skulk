package com.skulk.cms.application.dto.group;

import java.time.Instant;

public record InviteFilterDto(
        Long groupId,
        String groupCode,

        Long userId,
        String userUrl,

        String status,
        Instant createdAt,

        Integer page,
        Integer size
) {
}
