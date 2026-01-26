package com.example.basemodel.dto.blog;

import com.example.basemodel.domain.enums.BlogMediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BlogMediaRequest {

    @NotNull
    private BlogMediaType mediaType;

    @NotBlank
    private String objectKey;

    private String url;
    private Integer sortOrder;
}
