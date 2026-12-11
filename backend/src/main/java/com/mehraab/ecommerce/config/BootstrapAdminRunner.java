package com.mehraab.ecommerce.config;

import com.mehraab.ecommerce.constants.RoleCodes;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.repository.role.RoleRepository;
import com.mehraab.ecommerce.repository.user.UserRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the initial SUPER_ADMIN from environment variables on first boot when no SUPER_ADMIN
 * exists yet. Never overwrites or logs the password.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BootstrapAdminRunner implements ApplicationRunner {

    private final BootstrapAdminProperties properties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!properties.isConfigured()) {
            return;
        }
        if (userRepository.existsByRoles_Code(RoleCodes.SUPER_ADMIN)) {
            return;
        }
        Role superAdminRole = roleRepository.findByCode(RoleCodes.SUPER_ADMIN)
                .orElseThrow(() -> new IllegalStateException("Seeded SUPER_ADMIN role is missing"));

        User admin = new User();
        admin.setEmail(properties.email().trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(properties.password()));
        admin.setFirstName(properties.firstName());
        admin.setLastName(properties.lastName());
        admin.setUserType(UserType.STAFF);
        admin.setActive(true);
        admin.setEmailVerifiedAt(clock.instant());
        admin.getRoles().add(superAdminRole);
        userRepository.save(admin);
        log.info("Bootstrapped initial SUPER_ADMIN account for {}", admin.getEmail());
    }
}
