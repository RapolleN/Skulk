package com.skulk.cms.application.dto.group;

import com.skulk.cms.domain.entity.User;

import java.time.LocalDate;
import java.util.List;

public record GroupResponseDto(
        Long id,
        String code,
        String tccName,
        String tccUrl,
        String themeTcc,
        String summary,
        LocalDate formationDate,
        String imagePath,
        Integer membersNum,
        User leader,
        List<GroupMembersResponse> members
) {
}
