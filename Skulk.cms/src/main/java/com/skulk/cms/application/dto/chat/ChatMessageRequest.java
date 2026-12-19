
package com.skulk.cms.application.dto.chat;

public record ChatMessageRequest(
        String recipientUrl,
        String content
) {
}
 