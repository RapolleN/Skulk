package com.skulk.cms.application.dto.group;

import java.time.LocalDate;

public record GroupFilterDto(
        String tccName,
        String themeTCC,
        String summary,
        LocalDate formationDate,
        String code,
        Integer membersNum,

        Integer page,
        Integer size

) {
}
