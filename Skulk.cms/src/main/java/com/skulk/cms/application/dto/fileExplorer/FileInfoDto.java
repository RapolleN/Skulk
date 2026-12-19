package com.skulk.cms.application.dto.fileExplorer;

import java.time.Instant;

public record FileInfoDto(
        String name,
        Integer version,
        String receiverOrGroupName,
        String creator,
        Instant uploadDate,
        String code
) {
}
