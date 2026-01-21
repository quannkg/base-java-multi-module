package com.example.baseadmin.service;

import com.example.baseadmin.service.impl.UserGroupAdminServiceImpl;
import com.example.basemodel.domain.entity.GroupOrgScope;
import com.example.basemodel.domain.entity.UserGroup;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.user.UserGroupDto;
import com.example.basemodel.dto.user.UserGroupRequest;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.GroupOrgScopeRepository;
import com.example.basemodel.repository.MenuRepository;
import com.example.basemodel.repository.PermissionRepository;
import com.example.basemodel.repository.UserGroupRepository;
import com.example.basemodel.service.BaseService;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserGroupAdminService extends BaseService implements UserGroupAdminServiceImpl {

    private final UserGroupRepository userGroupRepository;
    private final PermissionRepository permissionRepository;
    private final MenuRepository menuRepository;
    private final GroupOrgScopeRepository groupOrgScopeRepository;

    public UserGroupAdminService(UserGroupRepository userGroupRepository,
                                 PermissionRepository permissionRepository,
                                 MenuRepository menuRepository,
                                 GroupOrgScopeRepository groupOrgScopeRepository) {
        this.userGroupRepository = userGroupRepository;
        this.permissionRepository = permissionRepository;
        this.menuRepository = menuRepository;
        this.groupOrgScopeRepository = groupOrgScopeRepository;
    }

    @Override
    public PageResponse<UserGroupDto> list(Integer page, Integer size, String sort) {
        Pageable pageable = buildPageable(page, size, sort, Sort.by(Sort.Direction.ASC, "name"));
        Page<UserGroup> pageResult = userGroupRepository.findAll(pageable);
        return PageResponse.<UserGroupDto>builder()
            .items(pageResult.map(this::toDto).getContent())
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .totalElements(pageResult.getTotalElements())
            .totalPages(pageResult.getTotalPages())
            .build();
    }

    @Override
    @Transactional
    public UserGroupDto save(UserGroupRequest request) {
        UserGroup group = request.getId() != null
            ? userGroupRepository.findById(request.getId()).orElseThrow(() -> new NotFoundException("Group not found"))
            : new UserGroup();
        group.setCode(request.getCode());
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setDataScope(request.getDataScope());
        group.setMenuScope(request.getMenuScope());
        if (request.getPermissionIds() != null) {
            group.setPermissions(request.getPermissionIds().stream()
                .map(id -> permissionRepository.findById(id).orElseThrow(() -> new NotFoundException("Permission not found")))
                .collect(Collectors.toSet()));
        }
        if (request.getMenuIds() != null) {
            group.setMenus(request.getMenuIds().stream()
                .map(id -> menuRepository.findById(id).orElseThrow(() -> new NotFoundException("Menu not found")))
                .collect(Collectors.toSet()));
        }
        UserGroup saved = userGroupRepository.save(group);
        if (request.getOrgScopeIds() != null) {
            groupOrgScopeRepository.deleteByUserGroupId(saved.getId());
            request.getOrgScopeIds().forEach(orgId -> {
                GroupOrgScope scope = GroupOrgScope.builder()
                    .userGroup(saved)
                    .orgId(orgId)
                    .build();
                groupOrgScopeRepository.save(scope);
            });
        }
        return toDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        UserGroup group = userGroupRepository.findById(id).orElseThrow(() -> new NotFoundException("Group not found"));
        userGroupRepository.delete(group);
    }

    private UserGroupDto toDto(UserGroup group) {
        Set<String> permissions = group.getPermissions().stream().map(p -> p.getCode()).collect(Collectors.toSet());
        Set<Long> orgs = group.getCustomOrgScopes().stream().map(GroupOrgScope::getOrgId).collect(Collectors.toSet());
        return UserGroupDto.builder()
            .id(group.getId())
            .code(group.getCode())
            .name(group.getName())
            .description(group.getDescription())
            .dataScope(group.getDataScope())
            .menuScope(group.getMenuScope())
            .permissions(permissions)
            .orgScopes(orgs)
            .build();
    }
}
