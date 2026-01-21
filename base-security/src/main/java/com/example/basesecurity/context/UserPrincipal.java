package com.example.basesecurity.context;

import com.example.basemodel.domain.enums.RoleType;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserPrincipal implements UserDetails {

    private final Long userId;
    private final String username;
    private final String password;
    private final RoleType role;
    private final Long orgId;
    private final Set<String> permissions;
    private final Set<GrantedAuthority> authorities;

    public UserPrincipal(Long userId,
                         String username,
                         String password,
                         RoleType role,
                         Long orgId,
                         Set<String> permissions) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.orgId = orgId;
        this.permissions = permissions != null ? permissions : new HashSet<>();
        this.authorities = buildAuthorities();
    }

    private Set<GrantedAuthority> buildAuthorities() {
        Set<GrantedAuthority> auths = new HashSet<>();
        auths.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        permissions.forEach(code -> auths.add(new SimpleGrantedAuthority(code)));
        return auths;
    }

    public Long getUserId() {
        return userId;
    }

    public RoleType getRole() {
        return role;
    }

    public Long getOrgId() {
        return orgId;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

