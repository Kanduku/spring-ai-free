package com.example.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ChatController {

    private final ChatService chatService;
    private final MessageStore store;

    public ChatController(ChatService chatService, MessageStore store) {
        this.chatService = chatService;
        this.store = store;
    }

    @PostMapping("/api/chat")
    public ChatService.ChatResponse chat(@RequestBody ChatService.ChatRequest req) {
        return chatService.chat(req == null ? null : req.message());
    }

    @GetMapping("/api/status")
    public Map<String, Object> status() {
        return Map.of(
                "app", "spring-ai-chat",
                "mode", chatService.isAiEnabled() ? "ai" : "demo",
                "model", chatService.getModel());
    }

    // ---------------- CRUD ----------------

    @GetMapping("/api/messages")
    public List<ChatMessage> list() {
        return store.findAll();
    }

    @GetMapping("/api/messages/{id}")
    public ResponseEntity<ChatMessage> get(@PathVariable long id) {
        return store.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/api/messages")
    public ResponseEntity<ChatMessage> create(@RequestBody MessageRequest req) {
        ChatService.ChatResponse answer = chatService.chat(req == null ? null : req.message());
        ChatMessage saved = store.create(
                req == null ? "" : req.message(),
                answer.reply(), answer.mode(), answer.model());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/api/messages/{id}")
    public ResponseEntity<ChatMessage> update(@PathVariable long id, @RequestBody MessageRequest req) {
        if (!store.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        ChatService.ChatResponse answer = chatService.chat(req == null ? null : req.message());
        ChatMessage updated = store.update(
                id,
                req == null ? "" : req.message(),
                answer.reply(), answer.mode(), answer.model()).orElseThrow();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/api/messages/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return store.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    public record MessageRequest(String message) {
    }
}
