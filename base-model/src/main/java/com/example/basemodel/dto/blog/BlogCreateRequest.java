package com.example.basemodel.dto.blog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;

@Data
public class BlogCreateRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String slug;

    private String summary;

    @NotBlank
    private String content;

    private String coverImageUrl;
    private List<String> tags;
    private List<String> categories;

    @Valid
    private List<BlogMediaRequest> media;
}
