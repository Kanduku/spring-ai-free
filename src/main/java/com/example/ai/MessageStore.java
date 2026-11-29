package com.example.ai;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Simple thread-safe in-memory store for chat records. */
@Service
public class MessageStore {

    private final Map<Long, ChatMessage> messages = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public List<ChatMessage> findAll() {
        return messages.values().stream()
                .sorted(Comparator.comparing(ChatMessage::id).reversed())
                .toList();
    }

    public Optional<ChatMessage> findById(long id) {
        return Optional.ofNullable(messages.get(id));
    }

    public ChatMessage create(String message, String reply, String mode, String model) {
        long id = sequence.getAndIncrement();
        ChatMessage saved = new ChatMessage(id, message, reply, mode, model, Instant.now());
        messages.put(id, saved);
        return saved;
    }

    public Optional<ChatMessage> update(long id, String message, String reply, String mode, String model) {
        if (!messages.containsKey(id)) {
            return Optional.empty();
        }
        ChatMessage existing = messages.get(id);
        ChatMessage updated = new ChatMessage(
                id, message, reply, mode, model, existing.createdAt());
        messages.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(long id) {
        return messages.remove(id) != null;
    }
}
