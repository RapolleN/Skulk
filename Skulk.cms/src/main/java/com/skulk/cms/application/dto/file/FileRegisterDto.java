package com.skulk.cms.application.dto.file;

import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.User;

import java.time.Instant;

public record FileRegisterDto(
        String fileName,
        String path,
        Integer version,
        String code,
        Group group,
        User author
) {
}
