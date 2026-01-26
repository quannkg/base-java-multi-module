package com.example.basemodel.dto.blog;

import com.example.basemodel.domain.enums.BlogMediaType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogMediaResponse {
    Long id;
    BlogMediaType mediaType;
    String objectKey;
    String url;
    Integer sortOrder;
}
