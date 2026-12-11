package com.mehraab.ecommerce.mapper.user;

import com.mehraab.ecommerce.dto.response.auth.UserSummaryResponse;
import com.mehraab.ecommerce.dto.response.user.StaffResponse;
import com.mehraab.ecommerce.entity.permission.Permission;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserMapper {

    @Mapping(target = "emailVerified", expression = "java(user.isEmailVerified())")
    @Mapping(target = "roles", expression = "java(mapRoleCodes(user.getRoles()))")
    @Mapping(target = "permissions", expression = "java(mapPermissionCodes(user.getRoles()))")
    UserSummaryResponse toSummary(User user);

    @Mapping(target = "roles", expression = "java(mapRoleCodes(user.getRoles()))")
    StaffResponse toStaffResponse(User user);

    default Set<String> mapRoleCodes(Set<Role> roles) {
        if (roles == null) {
            return Set.of();
        }
        return roles.stream().map(Role::getCode).collect(Collectors.toUnmodifiableSet());
    }

    default Set<String> mapPermissionCodes(Set<Role> roles) {
        if (roles == null) {
            return Set.of();
        }
        return roles.stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toUnmodifiableSet());
    }
}
