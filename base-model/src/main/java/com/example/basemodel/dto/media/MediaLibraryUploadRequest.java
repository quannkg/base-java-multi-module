package com.example.basemodel.dto.media;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MediaLibraryUploadRequest {
    @NotBlank
    private String fileName;
    @NotBlank
    private String contentType;
    private Long size;
}
