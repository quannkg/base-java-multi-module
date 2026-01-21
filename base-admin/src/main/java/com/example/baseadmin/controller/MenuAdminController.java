package com.example.baseadmin.controller;

import com.example.baseadmin.service.impl.MenuAdminServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.user.MenuDto;
import com.example.basemodel.dto.user.MenuRequest;
import com.example.basesecurity.annotation.RequirePermission;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/menus")
@Tag(name = "Admin Menus")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@RequirePermission(PermissionCodes.ADMIN_MENU_MANAGE)
public class MenuAdminController {

    private final MenuAdminServiceImpl menuAdminService;

    public MenuAdminController(MenuAdminServiceImpl menuAdminService) {
        this.menuAdminService = menuAdminService;
    }

    @GetMapping
    public ApiResponse<List<MenuDto>> list() {
        return ApiResponse.success(menuAdminService.list(), TraceIdHolder.getTraceId());
    }

    @PostMapping
    public ApiResponse<MenuDto> save(@Valid @RequestBody MenuRequest request) {
        return ApiResponse.success(menuAdminService.save(request), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        menuAdminService.delete(id);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }
}
