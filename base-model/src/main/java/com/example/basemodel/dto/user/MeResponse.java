package com.example.basemodel.dto.user;

import java.util.List;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MeResponse {
    private final UserProfileDto profile;
    private final Set<String> permissions;
    private final Set<String> groups;
    private final List<MenuDto> menus;
}

