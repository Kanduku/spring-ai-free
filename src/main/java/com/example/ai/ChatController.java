package com.example.ai;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/api/chat")
    public ChatService.ChatResponse chat(@RequestBody ChatService.ChatRequest request) {
        return chatService.chat(request == null ? null : request.message());
    }

    @GetMapping("/api/status")
    public Map<String, Object> status() {
        return Map.of(
                "app", "spring-ai-chat",
                "mode", chatService.isAiEnabled() ? "ai" : "demo",
                "model", chatService.getModel());
    }
}
