package com.example.basemodel.dto.user;

import com.example.basemodel.domain.enums.RoleType;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserProfileDto {
    private final Long id;
    private final String username;
    private final String fullName;
    private final RoleType role;
    private final Long orgId;
    private final Set<String> permissions;
    private final Set<String> groups;
}

