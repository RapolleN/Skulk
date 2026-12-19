package com.skulk.cms.application.dto.chat;

public record ChatGroupMessageRequest(
        String groupCode,
        String content
) {
}