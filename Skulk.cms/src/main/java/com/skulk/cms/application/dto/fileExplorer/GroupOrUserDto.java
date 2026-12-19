package com.skulk.cms.application.dto.fileExplorer;

import com.skulk.cms.domain.util.enums.GroupOrUserEnum;

public record GroupOrUserDto(
        String name,
        String url,
        String imagePath,
        GroupOrUserEnum type
) {
}
