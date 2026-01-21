package com.example.baseadmin.service.impl;

import com.example.basemodel.domain.entity.PermissionGroup;
import com.example.basemodel.dto.user.PermissionDto;
import com.example.basemodel.dto.user.PermissionGroupRequest;
import com.example.basemodel.dto.user.PermissionRequest;
import java.util.List;

public interface PermissionAdminServiceImpl {
    List<PermissionDto> listPermissions();
    PermissionDto savePermission(PermissionRequest request);
    PermissionGroup saveGroup(PermissionGroupRequest request);
}
