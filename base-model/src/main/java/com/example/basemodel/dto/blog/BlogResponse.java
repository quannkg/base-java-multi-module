package com.example.basemodel.dto.blog;

import com.example.basemodel.domain.enums.BlogStatus;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogResponse {
    Long id;
    String title;
    String slug;
    String summary;
    BlogStatus status;
    Instant publishedAt;
    String coverImageUrl;
    List<String> tags;
    List<String> categories;
    Integer likeCount;
    Integer commentCount;
    Long viewCount;
    Integer lastVersion;
    Instant createdAt;
    Instant updatedAt;
    List<BlogVersionResponse> versions;
    List<BlogMediaResponse> media;
}
