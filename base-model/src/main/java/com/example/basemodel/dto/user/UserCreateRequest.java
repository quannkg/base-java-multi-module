package com.example.basemodel.dto.user;

import com.example.basemodel.domain.enums.RoleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Data;

@Data
public class UserCreateRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    @NotNull
    private RoleType role;
    private Long orgId;
    private Set<Long> groupIds;
}

