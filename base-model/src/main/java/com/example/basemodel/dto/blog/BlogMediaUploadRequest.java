package com.example.basemodel.dto.blog;

import com.example.basemodel.domain.enums.BlogMediaType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogMediaUploadRequest {

    @NotBlank
    private String fileName;

    @NotBlank
    private String contentType;

    private BlogMediaType mediaType = BlogMediaType.INLINE;
}
