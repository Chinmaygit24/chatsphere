package com.chatapp.event;

import com.chatapp.dto.ChatMessageDto;
import com.chatapp.entity.Message;
import com.chatapp.service.MessageService;
import com.chatapp.service.PresenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final PresenceService presenceService;
    private final MessageService messageService;

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());

        String username = (String) headerAccessor.getSessionAttributes().get("username");
        Object roomIdAttr = headerAccessor.getSessionAttributes().get("roomId");

        if (username == null || roomIdAttr == null) {
            return;
        }

        Long roomId = Long.valueOf(roomIdAttr.toString());
        presenceService.leave(roomId, username);

        ChatMessageDto leaveMessage = ChatMessageDto.builder()
                .roomId(roomId)
                .sender(username)
                .content(username + " left the chat")
                .type(Message.MessageType.LEAVE)
                .build();

        messagingTemplate.convertAndSend("/topic/room/" + roomId, leaveMessage);
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/presence", presenceService.getOnlineUsers(roomId));

        log.info("User disconnected: {} from room {}", username, roomId);
    }
}
