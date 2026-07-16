package com.chatapp.controller;

import com.chatapp.dto.ChatMessageDto;
import com.chatapp.entity.Message;
import com.chatapp.service.MessageService;
import com.chatapp.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * Handles messages sent over the STOMP/WebSocket connection.
 * Clients send to /app/chat.sendMessage/{roomId} and /app/chat.join/{roomId};
 * broadcasts go out on /topic/room/{roomId} and /topic/room/{roomId}/presence.
 */
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MessageService messageService;
    private final PresenceService presenceService;

    @MessageMapping("/chat.sendMessage/{roomId}")
    public void sendMessage(@DestinationVariable Long roomId, ChatMessageDto message) {
        message.setRoomId(roomId);
        message.setType(Message.MessageType.CHAT);

        ChatMessageDto saved = messageService.save(message);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, saved);
    }

    @MessageMapping("/chat.join/{roomId}")
    public void joinRoom(@DestinationVariable Long roomId,
                          ChatMessageDto message,
                          SimpMessageHeaderAccessor headerAccessor) {

        // Stash username/roomId on the WS session so the disconnect listener can clean up presence
        headerAccessor.getSessionAttributes().put("username", message.getSender());
        headerAccessor.getSessionAttributes().put("roomId", roomId);

        presenceService.join(roomId, message.getSender());

        message.setRoomId(roomId);
        message.setType(Message.MessageType.JOIN);
        message.setContent(message.getSender() + " joined the chat");

        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/presence", presenceService.getOnlineUsers(roomId));
    }
}
