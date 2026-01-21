package com.example.baseclient.service;

import com.example.baseclient.service.impl.UserProfileServiceImpl;
import com.example.basemodel.domain.entity.Menu;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.dto.user.MeResponse;
import com.example.basemodel.dto.user.MenuDto;
import com.example.basemodel.dto.user.UserProfileDto;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.UserRepository;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
@org.springframework.transaction.annotation.Transactional(readOnly = true)
public class UserProfileService implements UserProfileServiceImpl {

    private final UserRepository userRepository;

    public UserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public MeResponse currentProfile() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        User user = userRepository.findWithGroupsById(current.getUserId()).orElseThrow(() -> new NotFoundException("User not found"));
        Set<String> groups = user.getGroups().stream().map(g -> g.getCode()).collect(Collectors.toSet());
        List<MenuDto> menus = user.getGroups().stream()
            .flatMap(group -> group.getMenus().stream())
            .collect(Collectors.toMap(Menu::getCode, this::toMenuDto, (a, b) -> a, java.util.LinkedHashMap::new))
            .values()
            .stream()
            .toList();
        return MeResponse.builder()
            .profile(UserProfileDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(user.getRole())
                .orgId(user.getOrgId())
                .permissions(current.getPermissions())
                .groups(groups)
                .build())
            .permissions(current.getPermissions())
            .groups(groups)
            .menus(menus)
            .build();
    }

    private MenuDto toMenuDto(Menu menu) {
        return MenuDto.builder()
            .code(menu.getCode())
            .name(menu.getName())
            .path(menu.getPath())
            .icon(menu.getIcon())
            .sortOrder(menu.getSortOrder())
            .build();
    }
}
