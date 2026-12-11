package com.mehraab.ecommerce.service.impl.user;

import com.mehraab.ecommerce.constants.RoleCodes;
import com.mehraab.ecommerce.dto.request.user.CreateStaffRequest;
import com.mehraab.ecommerce.dto.request.user.UpdateStaffRequest;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.user.StaffResponse;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.exception.BusinessRuleException;
import com.mehraab.ecommerce.exception.ConflictException;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.mapper.user.UserMapper;
import com.mehraab.ecommerce.repository.role.RoleRepository;
import com.mehraab.ecommerce.repository.user.UserRepository;
import com.mehraab.ecommerce.service.user.UserService;
import com.mehraab.ecommerce.util.PageUtil;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Set<String> ALLOWED_SORT = Set.of("createdAt", "email", "firstName", "lastName");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StaffResponse> listStaff(Pageable pageable) {
        Pageable sanitized = PageUtil.sanitize(pageable, ALLOWED_SORT, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<User> spec = (root, query, cb) -> cb.and(
                cb.equal(root.get("userType"), UserType.STAFF),
                cb.isNull(root.get("deletedAt")));
        Page<User> page = userRepository.findAll(spec, sanitized);
        return PageResponse.from(page, userMapper::toStaffResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public StaffResponse getStaff(Long id) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .filter(u -> u.getUserType() == UserType.STAFF)
                .orElseThrow(() -> new ResourceNotFoundException("Staff user", id));
        return userMapper.toStaffResponse(user);
    }

    @Override
    @Transactional
    public StaffResponse createStaff(CreateStaffRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        Set<Role> roles = resolveStaffRoles(request.roleCodes());

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());
        user.setUserType(UserType.STAFF);
        user.setActive(true);
        user.setRoles(roles);
        return userMapper.toStaffResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public StaffResponse updateStaff(Long id, UpdateStaffRequest request) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .filter(u -> u.getUserType() == UserType.STAFF)
                .orElseThrow(() -> new ResourceNotFoundException("Staff user", id));

        if (request.firstName() != null && !request.firstName().isBlank()) {
            user.setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null && !request.lastName().isBlank()) {
            user.setLastName(request.lastName().trim());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone().isBlank() ? null : request.phone().trim());
        }
        if (request.active() != null) {
            user.setActive(request.active());
        }
        if (request.roleCodes() != null && !request.roleCodes().isEmpty()) {
            user.setRoles(resolveStaffRoles(request.roleCodes()));
        }
        return userMapper.toStaffResponse(userRepository.save(user));
    }

    private Set<Role> resolveStaffRoles(Set<String> codes) {
        if (codes.contains(RoleCodes.CUSTOMER)) {
            throw new BusinessRuleException("CUSTOMER role cannot be assigned to staff");
        }
        List<Role> found = roleRepository.findByCodeIn(codes);
        if (found.size() != codes.size()) {
            throw new BusinessRuleException("One or more requested roles do not exist");
        }
        return new HashSet<>(found);
    }
}
