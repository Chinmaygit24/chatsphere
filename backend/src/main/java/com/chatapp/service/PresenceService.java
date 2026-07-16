package com.chatapp.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Tracks which usernames are currently online per room, in memory.
 * For a multi-instance deployment this would move to Redis, but for
 * a single-instance deployment (Render free tier) an in-memory map is fine.
 */
@Service
public class PresenceService {

    // roomId -> set of usernames currently in that room
    private final Map<Long, Set<String>> roomPresence = new ConcurrentHashMap<>();

    public void join(Long roomId, String username) {
        roomPresence.computeIfAbsent(roomId, id -> new CopyOnWriteArraySet<>()).add(username);
    }

    public void leave(Long roomId, String username) {
        Set<String> users = roomPresence.get(roomId);
        if (users != null) {
            users.remove(username);
        }
    }

    public Set<String> getOnlineUsers(Long roomId) {
        return roomPresence.getOrDefault(roomId, Set.of());
    }
}
