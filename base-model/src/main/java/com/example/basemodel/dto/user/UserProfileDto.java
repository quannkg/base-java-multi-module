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
    private final String displayName;
    private final String penName;
    private final String firstName;
    private final String lastName;
    private final String nickname;
    private final String pseudonym;
    private final String gender;
    private final String phoneNumber;
    private final String email;
    private final String address;
    private final String avatarUrl;
    private final String bio;
}
