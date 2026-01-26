package com.example.basemodel.dto.notification;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class NotificationResponse {
    Long id;
    String title;
    String content;
    String status;
    Instant createdAt;
    Instant deliveredAt;
}
