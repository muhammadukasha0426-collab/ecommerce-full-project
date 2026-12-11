package com.mehraab.ecommerce.security;

import com.mehraab.ecommerce.constants.SecurityConstants;
import com.mehraab.ecommerce.entity.permission.Permission;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import com.mehraab.ecommerce.enums.UserType;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Authenticated principal. Authorities: every permission code, {@code ROLE_<code>} for each role and
 * {@code TYPE_<STAFF|CUSTOMER>} which drives the admin/store path separation.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final UserType userType;
    private final Set<String> roles;
    private final Set<String> permissions;
    private final boolean enabled;
    private final boolean accountNonLocked;

    public UserPrincipal(Long id, String email, String passwordHash, UserType userType, Set<String> roles,
                         Set<String> permissions, boolean enabled, boolean accountNonLocked) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.userType = userType;
        this.roles = Set.copyOf(roles);
        this.permissions = Set.copyOf(permissions);
        this.enabled = enabled;
        this.accountNonLocked = accountNonLocked;
    }

    /** Principal built from a persisted user (credentials login / token issuance). */
    public static UserPrincipal from(User user, Instant now) {
        Set<String> roleCodes = new LinkedHashSet<>();
        Set<String> permissionCodes = new LinkedHashSet<>();
        for (Role role : user.getRoles()) {
            roleCodes.add(role.getCode());
            for (Permission permission : role.getPermissions()) {
                permissionCodes.add(permission.getCode());
            }
        }
        return new UserPrincipal(user.getId(), user.getEmail(), user.getPasswordHash(), user.getUserType(),
                roleCodes, permissionCodes, user.isActive(), !user.isLocked(now));
    }

    /** Principal rebuilt from verified JWT claims (no password, no database access). */
    public static UserPrincipal fromClaims(Long id, UserType type, Collection<String> roles,
                                           Collection<String> permissions) {
        return new UserPrincipal(id, null, null, type, Set.copyOf(roles), Set.copyOf(permissions), true, true);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new java.util.ArrayList<>();
        permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
        roles.forEach(r -> authorities.add(new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + r)));
        authorities.add(new SimpleGrantedAuthority(SecurityConstants.TYPE_AUTHORITY_PREFIX + userType.name()));
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
