package com.example.basemodel.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MenuRequest {
    private Long id;
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    private String path;
    private String icon;
    private Integer sortOrder;
}

