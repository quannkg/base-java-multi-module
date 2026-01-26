package com.example.basemodel.dto.blog;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogCommentRequest {
    @NotBlank
    private String content;
    private Long parentId;
}
