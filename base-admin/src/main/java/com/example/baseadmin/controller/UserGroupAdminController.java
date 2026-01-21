package com.example.baseadmin.controller;

import com.example.baseadmin.service.impl.UserGroupAdminServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.user.UserGroupDto;
import com.example.basemodel.dto.user.UserGroupRequest;
import com.example.basesecurity.annotation.RequirePermission;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/groups")
@Tag(name = "Admin Groups")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@RequirePermission(PermissionCodes.ADMIN_GROUP_MANAGE)
public class UserGroupAdminController {

    private final UserGroupAdminServiceImpl service;

    public UserGroupAdminController(UserGroupAdminServiceImpl service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<PageResponse<UserGroupDto>> list(@RequestParam(name = "page", defaultValue = "0") Integer page,
                                                        @RequestParam(name = "size", defaultValue = "20") Integer size,
                                                        @RequestParam(name = "sort", required = false) String sort) {
        return ApiResponse.success(service.list(page, size, sort), TraceIdHolder.getTraceId());
    }

    @PostMapping
    @Operation(summary = "Create or update user group")
    public ApiResponse<UserGroupDto> save(@Valid @RequestBody UserGroupRequest request) {
        return ApiResponse.success(service.save(request), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }
}
