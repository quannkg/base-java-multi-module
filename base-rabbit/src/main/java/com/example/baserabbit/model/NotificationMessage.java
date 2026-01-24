package com.example.baserabbit.model;

import java.time.Instant;
import java.util.Map;

public record NotificationMessage(
    Long userId,
    String title,
    String message,
    Map<String, Object> attributes,
    Instant createdAt
) {
    public NotificationMessage {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
        createdAt = createdAt == null ? Instant.now() : createdAt;
    }
}
