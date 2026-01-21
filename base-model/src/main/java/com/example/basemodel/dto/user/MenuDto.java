package com.example.basemodel.dto.user;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MenuDto {
    private final String code;
    private final String name;
    private final String path;
    private final String icon;
    private final Integer sortOrder;
}

