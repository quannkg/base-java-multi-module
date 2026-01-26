package com.example.basemodel.dto.blog;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogRealtimeEvent {
    String type;
    Long blogId;
    Long actorId;
    String actorName;
    String payload;
    Instant timestamp;
}
