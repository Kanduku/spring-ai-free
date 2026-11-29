package com.example.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Uses the real OpenAI model when OPENAI_API_KEY is configured.
 * Otherwise runs in DEMO mode so the app is fully usable without any key.
 */
@Service
public class ChatService {

    private final ChatClient chatClient;
    private final boolean aiEnabled;
    private final String model;

    public ChatService(ObjectProvider<ChatClient> chatClientProvider,
                       @Value("${OPENAI_API_KEY:}") String apiKey,
                       @Value("${spring.ai.openai.chat.options.model:gpt-4o-mini}") String model) {
        this.chatClient = chatClientProvider.getIfAvailable();
        this.model = model;
        this.aiEnabled = apiKey != null
                && !apiKey.isBlank()
                && !apiKey.startsWith("sk-demo");
    }

    public ChatResponse chat(String message) {
        if (message == null || message.isBlank()) {
            return new ChatResponse("Please type a message.", "demo", "none");
        }

        if (!aiEnabled || chatClient == null) {
            return new ChatResponse(demoReply(message), "demo", "none");
        }

        try {
            String reply = chatClient.prompt()
                    .user(message)
                    .call()
                    .content();
            return new ChatResponse(
                    reply == null || reply.isBlank() ? "(empty response)" : reply,
                    "ai",
                    model);
        } catch (Exception ex) {
            return new ChatResponse(
                    "AI request failed: " + ex.getMessage()
                            + "\n\nMeanwhile, here is a demo reply:\n\n" + demoReply(message),
                    "error",
                    model);
        }
    }

    public boolean isAiEnabled() {
        return aiEnabled && chatClient != null;
    }

    public String getModel() {
        return model;
    }

    private String demoReply(String message) {
        String q = message.trim();
        if (q.length() > 90) {
            q = q.substring(0, 87) + "...";
        }
        return """
                Demo mode — you asked: "%s"

                This Spring AI app is running, but no OPENAI_API_KEY is configured yet,
                so I'm replying locally instead of calling a model.

                To switch on real AI replies, set the environment variable on the server:

                  OPENAI_API_KEY=sk-your-real-key

                then restart the service. The same endpoint will start using %s automatically.
                """.formatted(q, model);
    }

    public record ChatRequest(String message) {
    }

    public record ChatResponse(String reply, String mode, String model) {
    }
}
