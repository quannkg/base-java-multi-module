package com.example.basemodel.dto.blog;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FollowStatusResponse {
    boolean following;
    long followerCount;
}
