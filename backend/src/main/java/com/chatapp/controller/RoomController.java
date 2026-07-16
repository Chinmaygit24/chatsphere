package com.chatapp.controller;

import com.chatapp.dto.ChatMessageDto;
import com.chatapp.dto.RoomRequest;
import com.chatapp.dto.RoomResponse;
import com.chatapp.service.MessageService;
import com.chatapp.service.PresenceService;
import com.chatapp.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;
    private final MessageService messageService;
    private final PresenceService presenceService;

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request,
                                                    Authentication authentication) {
        return ResponseEntity.ok(roomService.createRoom(request, authentication.getName()));
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<ChatMessageDto>> getHistory(@PathVariable Long roomId) {
        return ResponseEntity.ok(messageService.getRecentHistory(roomId));
    }

    @GetMapping("/{roomId}/online")
    public ResponseEntity<Set<String>> getOnlineUsers(@PathVariable Long roomId) {
        return ResponseEntity.ok(presenceService.getOnlineUsers(roomId));
    }
}
