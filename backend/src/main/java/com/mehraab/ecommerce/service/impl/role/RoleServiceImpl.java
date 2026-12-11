package com.mehraab.ecommerce.service.impl.role;

import com.mehraab.ecommerce.dto.response.role.PermissionResponse;
import com.mehraab.ecommerce.dto.response.role.RoleResponse;
import com.mehraab.ecommerce.mapper.role.RoleMapper;
import com.mehraab.ecommerce.repository.permission.PermissionRepository;
import com.mehraab.ecommerce.repository.role.RoleRepository;
import com.mehraab.ecommerce.service.role.RoleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> listRoles() {
        return roleRepository.findAllByOrderByCodeAsc().stream()
                .map(roleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> listPermissions() {
        return permissionRepository.findAllByOrderByModuleAscCodeAsc().stream()
                .map(roleMapper::toPermissionResponse)
                .toList();
    }
}
