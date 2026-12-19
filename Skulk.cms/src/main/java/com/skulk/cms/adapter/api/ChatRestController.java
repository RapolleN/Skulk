package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.chat.ChatConversationDto;
import com.skulk.cms.application.dto.chat.ChatMessageDto;
import com.skulk.cms.application.usecase.ChatUsecase;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatRestController {
    private final ChatUsecase usecase;

    @GetMapping("/conversations")
    public ResponseEntity<@NonNull List<ChatConversationDto>> searchConversations(Authentication authentication) {
        return ResponseEntity.ok(usecase.searchConversations(authentication.getName()));
    }

    @GetMapping("/messages")
    public ResponseEntity<@NonNull List<ChatMessageDto>> searchMessages(
            Authentication authentication,
            @RequestParam("with") String otherUrl) {
        return ResponseEntity.ok(usecase.searchMessages(authentication.getName(), otherUrl));
    }

    @GetMapping("/groups/{groupCode}/messages")
    public ResponseEntity<@NonNull List<ChatMessageDto>> searchGroupMessages(
            Authentication authentication,
            @PathVariable String groupCode) {
        return ResponseEntity.ok(usecase.searchGroupMessages(authentication.getName(), groupCode));
    }

    @GetMapping("/contacts/{userUrl}")
    public ResponseEntity<@NonNull ChatConversationDto> searchContact(
            Authentication authentication,
            @PathVariable String userUrl) {
        return ResponseEntity.ok(usecase.searchContact(authentication.getName(), userUrl));
    }
}