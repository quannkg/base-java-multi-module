package com.example.basemodel.dto.blog;

import com.example.basemodel.domain.enums.BlogVersionStatus;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogVersionResponse {
    Long id;
    Integer versionNumber;
    BlogVersionStatus status;
    String content;
    Instant createdAt;
    Long createdBy;
}
