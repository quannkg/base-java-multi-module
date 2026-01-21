package com.example.basemodel.dto.user;

import com.example.basemodel.domain.enums.DataScope;
import com.example.basemodel.domain.enums.MenuScope;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserGroupDto {
    private final Long id;
    private final String code;
    private final String name;
    private final String description;
    private final DataScope dataScope;
    private final MenuScope menuScope;
    private final Set<String> permissions;
    private final Set<Long> orgScopes;
}

