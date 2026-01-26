package com.example.basemodel.dto.blog;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;

@Data
public class BlogUpdateRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String slug;

    private String summary;
    private String coverImageUrl;
    private List<String> tags;
    private List<String> categories;
}
