package com.example.basemodel.dto.user;

import com.example.basemodel.domain.enums.RoleType;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Data;

@Data
public class UserUpdateRequest {
    @NotNull
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private Long orgId;
    private RoleType role;
    private Set<Long> groupIds;
}

