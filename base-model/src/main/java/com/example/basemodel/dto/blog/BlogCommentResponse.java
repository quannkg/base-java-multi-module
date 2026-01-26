package com.example.basemodel.dto.blog;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogCommentResponse {
    Long id;
    Long blogId;
    Long parentId;
    Long userId;
    String username;
    String content;
    Integer likeCount;
    Instant createdAt;
    Instant updatedAt;
    boolean deleted;
    List<BlogCommentResponse> replies;
}
