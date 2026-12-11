package com.mehraab.ecommerce.service.role;

import com.mehraab.ecommerce.dto.response.role.PermissionResponse;
import com.mehraab.ecommerce.dto.response.role.RoleResponse;
import java.util.List;

public interface RoleService {

    List<RoleResponse> listRoles();

    List<PermissionResponse> listPermissions();
}
