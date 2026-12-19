package com.skulk.cms.application.dto.fileExplorer;

public record FileExplorerFilterDto(
        String userUrl,

        String groupUrl,
        String receiveUrl,

        Integer page,
        Integer size
) {
}
