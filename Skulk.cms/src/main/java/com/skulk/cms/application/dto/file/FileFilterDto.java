package com.skulk.cms.application.dto.file;

import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.User;

import java.time.Instant;

public record FileFilterDto(
        String fileName,
        String path,
        String version,
        Group group,
        User author,
        User receiver,
        Instant uploadDate,

        String tccUrl,
        String userUrl,

        Integer page,
        Integer size
) {
}
