package com.example.basemodel.dto.blog;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogLikeResponse {
    boolean liked;
    long likeCount;
}
