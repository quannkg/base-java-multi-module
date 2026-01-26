package com.example.basemodel.dto.blog;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogCommentUpdateRequest {
    @NotBlank
    private String content;
}
