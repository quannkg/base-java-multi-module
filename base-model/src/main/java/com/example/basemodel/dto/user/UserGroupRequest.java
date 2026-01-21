package com.example.basemodel.dto.user;

import com.example.basemodel.domain.enums.DataScope;
import com.example.basemodel.domain.enums.MenuScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Data;

@Data
public class UserGroupRequest {
    private Long id;
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    private String description;
    @NotNull
    private DataScope dataScope;
    @NotNull
    private MenuScope menuScope;
    private Set<Long> permissionIds;
    private Set<Long> menuIds;
    private Set<Long> orgScopeIds;
}

