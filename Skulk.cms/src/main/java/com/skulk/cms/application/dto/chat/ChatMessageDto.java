package com.skulk.cms.application.dto.chat;

/**
 * Nas conversas privadas groupCode é nulo. Nas mensagens de grupo recipientUrl é nulo
 * e groupCode identifica o grupo.
 */
public record ChatMessageDto(
        Long id,
        String senderUrl,
        String recipientUrl,
        String content,
        String sentAt,
        String groupCode,
        String senderName
) {
}