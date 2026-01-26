package com.example.basemodel.dto.media;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MediaLibraryUploadResponse {
    Long mediaId;
    String objectKey;
    String uploadUrl;
    String downloadUrl;
}
