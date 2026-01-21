package com.example.baseadmin.service;

import com.example.baseadmin.service.impl.PermissionAdminServiceImpl;
import com.example.basemodel.domain.entity.Permission;
import com.example.basemodel.domain.entity.PermissionGroup;
import com.example.basemodel.dto.user.PermissionDto;
import com.example.basemodel.dto.user.PermissionGroupRequest;
import com.example.basemodel.dto.user.PermissionRequest;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.PermissionGroupRepository;
import com.example.basemodel.repository.PermissionRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PermissionAdminService implements PermissionAdminServiceImpl {

    private final PermissionRepository permissionRepository;
    private final PermissionGroupRepository permissionGroupRepository;

    public PermissionAdminService(PermissionRepository permissionRepository,
                                  PermissionGroupRepository permissionGroupRepository) {
        this.permissionRepository = permissionRepository;
        this.permissionGroupRepository = permissionGroupRepository;
    }

    @Override
    public List<PermissionDto> listPermissions() {
        return permissionRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PermissionDto savePermission(PermissionRequest request) {
        PermissionGroup group = permissionGroupRepository.findById(request.getPermissionGroupId())
            .orElseThrow(() -> new NotFoundException("Permission group not found"));
        Permission permission = request.getId() != null
            ? permissionRepository.findById(request.getId()).orElseThrow(() -> new NotFoundException("Permission not found"))
            : new Permission();
        permission.setCode(request.getCode());
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        permission.setPermissionGroup(group);
        return toDto(permissionRepository.save(permission));
    }

    @Override
    @Transactional
    public PermissionGroup saveGroup(PermissionGroupRequest request) {
        PermissionGroup group = request.getId() != null
            ? permissionGroupRepository.findById(request.getId()).orElseThrow(() -> new NotFoundException("Permission group not found"))
            : new PermissionGroup();
        group.setCode(request.getCode());
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        return permissionGroupRepository.save(group);
    }

    private PermissionDto toDto(Permission permission) {
        return PermissionDto.builder()
            .id(permission.getId())
            .code(permission.getCode())
            .name(permission.getName())
            .groupCode(permission.getPermissionGroup() != null ? permission.getPermissionGroup().getCode() : null)
            .build();
    }
}
