package com.skulk.cms.application.dto.issue;

import com.skulk.cms.domain.util.enums.EventColor;

import java.time.Instant;

public record CalendarEventDto(
        Long id,
        String title,
        String description,
        EventColor color,
        Instant limitDate,
        String type,
        String groupCode
) {
}
