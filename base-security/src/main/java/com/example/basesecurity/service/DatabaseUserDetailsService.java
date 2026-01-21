package com.example.basesecurity.service;

import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.enums.RoleType;
import com.example.basemodel.repository.UserRepository;
import com.example.basesecurity.context.UserPrincipal;
import java.util.HashSet;
import java.util.Set;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserPrincipal(
            user.getId(),
            user.getUsername(),
            user.getPassword(),
            user.getRole(),
            user.getOrgId(),
            resolvePermissions(user)
        );
    }

    private Set<String> resolvePermissions(User user) {
        if (user.getRole() == RoleType.SUPER_ADMIN) {
            return new HashSet<>(Set.of(PermissionCodes.ADMIN_USER_VIEW, PermissionCodes.ADMIN_GROUP_MANAGE, PermissionCodes.ADMIN_MENU_MANAGE, PermissionCodes.ASSET_READ, PermissionCodes.ASSET_WRITE));
        }
        Set<String> permissions = new HashSet<>();
        user.getGroups().forEach(g -> g.getPermissions().forEach(p -> permissions.add(p.getCode())));
        if (user.getRole() == RoleType.ADMIN) {
            permissions.add(PermissionCodes.ADMIN_USER_VIEW);
        }
        return permissions;
    }
}

