package com.skulk.cms.application.dto.chat;

/**
 * type = "PRIVATE": userUrl preenchido, groupCode nulo.
 * type = "GROUP": groupCode preenchido, userUrl nulo (name é o nome do grupo).
 */
public record ChatConversationDto(
        String type,
        String userUrl,
        String groupCode,
        String name,
        String imagePath,
        String lastMessage,
        String lastMessageAt,  // Instant em ISO-8601
        String lastSenderUrl
) {
}