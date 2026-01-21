package com.example.basemodel.dto.user;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PermissionDto {
    private final Long id;
    private final String code;
    private final String name;
    private final String groupCode;
}

