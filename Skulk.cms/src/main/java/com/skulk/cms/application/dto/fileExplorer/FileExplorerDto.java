package com.skulk.cms.application.dto.fileExplorer;

import java.time.Instant;

public record FileExplorerDto(
    String name,
    String extension,
    String urlOrContent,
    Instant uploadDate,
    Integer version
) {
}
