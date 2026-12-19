package com.skulk.cms.application.dto.group;

import com.skulk.cms.domain.util.enums.UserType;

public record GroupMembersResponse(
        Long id,
        String name,
        String url,
        String imagePath,
        UserType userType) {
}
