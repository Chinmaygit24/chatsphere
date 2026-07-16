package com.chatapp.service;

import com.chatapp.dto.RoomRequest;
import com.chatapp.dto.RoomResponse;
import com.chatapp.entity.Room;
import com.chatapp.exception.BadRequestException;
import com.chatapp.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomResponse createRoom(RoomRequest request, String createdBy) {
        if (roomRepository.existsByName(request.getName())) {
            throw new BadRequestException("A room with this name already exists");
        }

        Room room = Room.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdBy(createdBy)
                .build();

        return toResponse(roomRepository.save(room));
    }

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream().map(this::toResponse).toList();
    }

    private RoomResponse toResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .description(room.getDescription())
                .createdBy(room.getCreatedBy())
                .createdAt(room.getCreatedAt())
                .build();
    }
}
