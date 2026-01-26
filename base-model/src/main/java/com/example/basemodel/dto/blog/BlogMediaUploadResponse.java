package com.example.basemodel.dto.blog;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogMediaUploadResponse {
    String objectKey;
    String uploadUrl;
    String downloadUrl;
}
