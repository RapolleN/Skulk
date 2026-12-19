package com.skulk.cms.application.dto.group;

import java.time.LocalDate;

public record GroupUpdateDto(
        long id,
        String tccName,
        String themeTCC,
        String summary,
        LocalDate formationDate,
        String img
) {
}
