package com.mehraab.ecommerce.mapper.role;

import com.mehraab.ecommerce.dto.response.role.PermissionResponse;
import com.mehraab.ecommerce.dto.response.role.RoleResponse;
import com.mehraab.ecommerce.entity.permission.Permission;
import com.mehraab.ecommerce.entity.role.Role;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface RoleMapper {

    @Mapping(target = "permissions", expression = "java(mapPermissions(role.getPermissions()))")
    RoleResponse toResponse(Role role);

    PermissionResponse toPermissionResponse(Permission permission);

    default Set<String> mapPermissions(Set<Permission> permissions) {
        if (permissions == null) {
            return Set.of();
        }
        return permissions.stream().map(Permission::getCode).collect(Collectors.toUnmodifiableSet());
    }
}
