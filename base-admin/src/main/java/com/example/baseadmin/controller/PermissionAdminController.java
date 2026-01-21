package com.example.baseadmin.controller;

import com.example.baseadmin.service.impl.PermissionAdminServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.user.PermissionDto;
import com.example.basemodel.dto.user.PermissionGroupRequest;
import com.example.basemodel.dto.user.PermissionRequest;
import com.example.basesecurity.annotation.RequirePermission;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/permissions")
@Tag(name = "Admin Permissions")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@RequirePermission(PermissionCodes.ADMIN_PERMISSION_MANAGE)
public class PermissionAdminController {

    private final PermissionAdminServiceImpl permissionAdminService;

    public PermissionAdminController(PermissionAdminServiceImpl permissionAdminService) {
        this.permissionAdminService = permissionAdminService;
    }

    @GetMapping
    public ApiResponse<List<PermissionDto>> allPermissions() {
        return ApiResponse.success(permissionAdminService.listPermissions(), TraceIdHolder.getTraceId());
    }

    @PostMapping
    public ApiResponse<PermissionDto> savePermission(@Valid @RequestBody PermissionRequest request) {
        return ApiResponse.success(permissionAdminService.savePermission(request), TraceIdHolder.getTraceId());
    }

    @PostMapping("/groups")
    public ApiResponse<Void> saveGroup(@Valid @RequestBody PermissionGroupRequest request) {
        permissionAdminService.saveGroup(request);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }
}
