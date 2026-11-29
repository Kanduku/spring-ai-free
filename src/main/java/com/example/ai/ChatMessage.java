package com.example.ai;

import java.time.Instant;

public record ChatMessage(
        Long id,
        String message,
        String reply,
        String mode,
        String model,
        Instant createdAt
) {
}
