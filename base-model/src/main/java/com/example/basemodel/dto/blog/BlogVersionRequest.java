package com.example.basemodel.dto.blog;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogVersionRequest {

    @NotBlank
    private String content;

    private boolean publish;
}
