package com.chatapp.service;

import com.chatapp.dto.ChatMessageDto;
import com.chatapp.entity.Message;
import com.chatapp.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    public ChatMessageDto save(ChatMessageDto dto) {
        Message message = Message.builder()
                .roomId(dto.getRoomId())
                .sender(dto.getSender())
                .content(dto.getContent())
                .type(dto.getType() == null ? Message.MessageType.CHAT : dto.getType())
                .build();

        Message saved = messageRepository.save(message);
        return toDto(saved);
    }

    public List<ChatMessageDto> getRecentHistory(Long roomId) {
        return messageRepository.findTop50ByRoomIdOrderByTimestampDesc(roomId)
                .stream()
                .map(this::toDto)
                .sorted(Comparator.comparing(ChatMessageDto::getTimestamp))
                .toList();
    }

    private ChatMessageDto toDto(Message message) {
        return ChatMessageDto.builder()
                .id(message.getId())
                .roomId(message.getRoomId())
                .sender(message.getSender())
                .content(message.getContent())
                .type(message.getType())
                .timestamp(message.getTimestamp())
                .build();
    }
}
