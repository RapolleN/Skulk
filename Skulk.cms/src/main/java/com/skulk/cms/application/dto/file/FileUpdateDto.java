package com.skulk.cms.application.dto.file;

import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.User;

import java.time.Instant;

public record FileUpdateDto(
        Long id,
        String fileName,
        String path,
        String version
) {
}
