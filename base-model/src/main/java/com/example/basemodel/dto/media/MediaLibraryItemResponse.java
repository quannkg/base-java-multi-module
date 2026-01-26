package com.example.basemodel.dto.media;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MediaLibraryItemResponse {
    Long id;
    String objectKey;
    String url;
    String fileName;
    String contentType;
    Long size;
    String status;
    Instant createdAt;
    String downloadUrl;
}
