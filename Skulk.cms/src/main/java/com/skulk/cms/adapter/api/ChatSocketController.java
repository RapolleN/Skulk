package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.chat.ChatGroupMessageRequest;
import com.skulk.cms.application.dto.chat.ChatMessageDto;
import com.skulk.cms.application.dto.chat.ChatMessageRequest;
import com.skulk.cms.application.usecase.ChatUsecase;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatSocketController {
    private final ChatUsecase usecase;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void send(@Payload ChatMessageRequest request, Principal principal) {
        ChatMessageDto message = usecase.send(principal.getName(), request.recipientUrl(), request.content());

        // Cliente assina /user/queue/messages. O remetente também recebe (confirmação e outras abas abertas).
        messagingTemplate.convertAndSendToUser(message.recipientUrl(), "/queue/messages", message);
        messagingTemplate.convertAndSendToUser(message.senderUrl(), "/queue/messages", message);
    }

    @MessageMapping("/chat.group.send")
    public void sendToGroup(@Payload ChatGroupMessageRequest request, Principal principal) {
        ChatMessageDto message = usecase.sendToGroup(principal.getName(), request.groupCode(), request.content());

        // Cada membro (inclusive o remetente) recebe na própria fila /user/queue/messages,
        // a mesma que o cliente já assina. Assim ninguém precisa assinar um tópico aberto do grupo.
        usecase.groupMemberUrls(request.groupCode())
                .forEach(url -> messagingTemplate.convertAndSendToUser(url, "/queue/messages", message));
    }

    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public String handleException(Exception exception) {
        return exception.getMessage();
    }
}