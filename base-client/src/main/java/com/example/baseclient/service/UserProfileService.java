package com.example.baseclient.service;

import com.example.baseclient.service.impl.UserProfileServiceImpl;
import com.example.basemodel.domain.entity.Menu;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.entity.UserProfile;
import com.example.basemodel.dto.user.MeResponse;
import com.example.basemodel.dto.user.MenuDto;
import com.example.basemodel.dto.user.UserProfileDto;
import com.example.basemodel.dto.user.UserProfileUpdateRequest;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.UserProfileRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserProfileService implements UserProfileServiceImpl {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserRepository userRepository,
                              UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse currentProfile() {
        UserPrincipal current = requireCurrentUser();
        User user = userRepository.findWithGroupsById(current.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
        UserProfile profile = userProfileRepository.findById(user.getId()).orElse(null);
        Set<String> groups = extractGroups(user);
        List<MenuDto> menus = buildMenus(user);
        return MeResponse.builder()
            .profile(toDto(user, profile, current.getPermissions(), groups))
            .permissions(current.getPermissions())
            .groups(groups)
            .menus(menus)
            .build();
    }

    @Override
    @Transactional
    public UserProfileDto updateProfile(UserProfileUpdateRequest request) {
        UserPrincipal current = requireCurrentUser();
        User user = userRepository.findWithGroupsById(current.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
        UserProfile profile = userProfileRepository.findById(user.getId())
            .orElseGet(() -> UserProfile.builder().user(user).build());
        applyUpdates(profile, request);
        userProfileRepository.save(profile);
        return toDto(user, profile, current.getPermissions(), extractGroups(user));
    }

    private void applyUpdates(UserProfile profile, UserProfileUpdateRequest request) {
        if (request.getFirstName() != null) {
            profile.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            profile.setLastName(request.getLastName());
        }
        if (request.getNickname() != null) {
            profile.setNickname(request.getNickname());
        }
        if (request.getPseudonym() != null) {
            profile.setPseudonym(request.getPseudonym());
            profile.setPenName(request.getPseudonym());
        }
        if (request.getGender() != null) {
            profile.setGender(request.getGender());
        }
        if (request.getPhoneNumber() != null) {
            profile.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getEmail() != null) {
            profile.setEmail(request.getEmail());
        }
        if (request.getAddress() != null) {
            profile.setAddress(request.getAddress());
        }
        if (request.getDisplayName() != null) {
            profile.setDisplayName(request.getDisplayName());
        }
        if (request.getAvatarUrl() != null) {
            profile.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (StringUtils.hasText(request.getPseudonym()) && profile.getPenName() == null) {
            profile.setPenName(request.getPseudonym());
        }
    }

    private List<MenuDto> buildMenus(User user) {
        return user.getGroups().stream()
            .flatMap(group -> group.getMenus().stream())
            .collect(Collectors.toMap(Menu::getCode, this::toMenuDto, (a, b) -> a, LinkedHashMap::new))
            .values()
            .stream()
            .toList();
    }

    private Set<String> extractGroups(User user) {
        return user.getGroups().stream().map(g -> g.getCode()).collect(Collectors.toSet());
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

    private UserProfileDto toDto(User user, UserProfile profile, Set<String> permissions, Set<String> groups) {
        String pseudonym = null;
        if (profile != null) {
            pseudonym = profile.getPseudonym() != null ? profile.getPseudonym() : profile.getPenName();
        }
        return UserProfileDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .role(user.getRole())
            .orgId(user.getOrgId())
            .permissions(permissions)
            .groups(groups)
            .displayName(profile != null ? profile.getDisplayName() : null)
            .penName(profile != null ? profile.getPenName() : null)
            .firstName(profile != null ? profile.getFirstName() : null)
            .lastName(profile != null ? profile.getLastName() : null)
            .nickname(profile != null ? profile.getNickname() : null)
            .pseudonym(pseudonym)
            .gender(profile != null ? profile.getGender() : null)
            .phoneNumber(profile != null ? profile.getPhoneNumber() : null)
            .email(profile != null ? profile.getEmail() : null)
            .address(profile != null ? profile.getAddress() : null)
            .avatarUrl(profile != null ? profile.getAvatarUrl() : null)
            .bio(profile != null ? profile.getBio() : null)
            .build();
    }

    private UserPrincipal requireCurrentUser() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        return current;
    }
}
