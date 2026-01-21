package com.example.baseadmin.controller;

import com.example.baseadmin.service.impl.UserAdminServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.user.UserCreateRequest;
import com.example.basemodel.dto.user.UserDto;
import com.example.basemodel.dto.user.UserUpdateRequest;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/users")
@Tag(name = "Admin Users")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@RequirePermission(PermissionCodes.ADMIN_USER_VIEW)
public class UserAdminController {

    private final UserAdminServiceImpl userAdminService;

    public UserAdminController(UserAdminServiceImpl userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    @Operation(summary = "List users")
    public ApiResponse<PageResponse<UserDto>> list(@RequestParam(name = "page", defaultValue = "0") Integer page,
                                                   @RequestParam(name = "size", defaultValue = "20") Integer size,
                                                   @RequestParam(name = "sort", required = false) String sort) {
        return ApiResponse.success(userAdminService.list(page, size, sort), TraceIdHolder.getTraceId());
    }

    @PostMapping
    @Operation(summary = "Create user")
    public ApiResponse<UserDto> create(@Valid @RequestBody UserCreateRequest request) {
        return ApiResponse.success(userAdminService.create(request), TraceIdHolder.getTraceId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    public ApiResponse<UserDto> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        request.setId(id);
        return ApiResponse.success(userAdminService.update(id, request), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userAdminService.delete(id);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }
}
