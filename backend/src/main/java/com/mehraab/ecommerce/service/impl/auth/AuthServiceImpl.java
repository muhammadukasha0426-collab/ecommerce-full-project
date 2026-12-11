package com.mehraab.ecommerce.service.impl.auth;

import com.mehraab.ecommerce.config.AuthProperties;
import com.mehraab.ecommerce.config.JwtProperties;
import com.mehraab.ecommerce.constants.RoleCodes;
import com.mehraab.ecommerce.dto.request.auth.ForgotPasswordRequest;
import com.mehraab.ecommerce.dto.request.auth.LoginRequest;
import com.mehraab.ecommerce.dto.request.auth.RegisterRequest;
import com.mehraab.ecommerce.dto.request.auth.ResetPasswordRequest;
import com.mehraab.ecommerce.dto.response.auth.AuthResponse;
import com.mehraab.ecommerce.dto.response.auth.AuthSessionResult;
import com.mehraab.ecommerce.dto.response.auth.UserSummaryResponse;
import com.mehraab.ecommerce.entity.auth.AccountActivationToken;
import com.mehraab.ecommerce.entity.auth.PasswordResetToken;
import com.mehraab.ecommerce.entity.auth.RefreshToken;
import com.mehraab.ecommerce.entity.customer.Customer;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import com.mehraab.ecommerce.enums.ErrorCode;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.exception.ApiException;
import com.mehraab.ecommerce.exception.AuthenticationFailedException;
import com.mehraab.ecommerce.exception.ConflictException;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.mapper.user.UserMapper;
import com.mehraab.ecommerce.repository.auth.AccountActivationTokenRepository;
import com.mehraab.ecommerce.repository.auth.PasswordResetTokenRepository;
import com.mehraab.ecommerce.repository.auth.RefreshTokenRepository;
import com.mehraab.ecommerce.repository.customer.CustomerRepository;
import com.mehraab.ecommerce.repository.role.RoleRepository;
import com.mehraab.ecommerce.repository.user.UserRepository;
import com.mehraab.ecommerce.security.JwtService;
import com.mehraab.ecommerce.security.UserPrincipal;
import com.mehraab.ecommerce.service.auth.AuthService;
import com.mehraab.ecommerce.util.TokenUtil;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final AccountActivationTokenRepository activationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AuthProperties authProperties;
    private final JwtProperties jwtProperties;
    private final Clock clock;

    @Override
    @Transactional(noRollbackFor = AuthenticationFailedException.class)
    public AuthSessionResult adminLogin(LoginRequest request, String ip, String userAgent) {
        return loginForType(request, UserType.STAFF, ip, userAgent);
    }

    @Override
    @Transactional(noRollbackFor = AuthenticationFailedException.class)
    public AuthSessionResult customerLogin(LoginRequest request, String ip, String userAgent) {
        return loginForType(request, UserType.CUSTOMER, ip, userAgent);
    }

    @Override
    @Transactional
    public AuthSessionResult customerRegister(RegisterRequest request, String ip, String userAgent) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        Role customerRole = roleRepository.findByCode(RoleCodes.CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("Seeded CUSTOMER role is missing"));

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());
        user.setUserType(UserType.CUSTOMER);
        user.setActive(true);
        user.getRoles().add(customerRole);
        user = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setLastActiveAt(clock.instant());
        customerRepository.save(customer);

        issueActivationToken(user);
        return createSession(user, UUID.randomUUID(), ip, userAgent);
    }

    @Override
    @Transactional(noRollbackFor = AuthenticationFailedException.class)
    public AuthSessionResult refresh(String rawRefreshToken, String ip, String userAgent) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new AuthenticationFailedException("Refresh token is missing");
        }
        Instant now = clock.instant();
        String hash = TokenUtil.sha256Hex(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new AuthenticationFailedException("Invalid refresh token"));

        if (existing.isRevoked()) {
            // Reuse of a rotated/revoked token indicates theft: revoke the entire family.
            refreshTokenRepository.revokeFamily(existing.getFamilyId(), now);
            log.warn("Refresh token reuse detected for userId={} familyId={}", existing.getUser().getId(), existing.getFamilyId());
            throw new AuthenticationFailedException("Refresh token has been revoked");
        }
        if (existing.isExpired(now)) {
            throw new AuthenticationFailedException(ErrorCode.TOKEN_EXPIRED, "Refresh token has expired");
        }

        User user = existing.getUser();
        if (user.isDeleted() || !user.isActive() || user.isLocked(now)) {
            refreshTokenRepository.revokeFamily(existing.getFamilyId(), now);
            throw new AuthenticationFailedException("Account is disabled or locked");
        }

        AuthSessionResult next = createSession(user, existing.getFamilyId(), ip, userAgent);
        existing.setRevokedAt(now);
        refreshTokenRepository.save(existing);
        return next;
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken, Long userId) {
        Instant now = clock.instant();
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenRepository.findByTokenHash(TokenUtil.sha256Hex(rawRefreshToken))
                    .ifPresent(token -> refreshTokenRepository.revokeFamily(token.getFamilyId(), now));
        } else if (userId != null) {
            refreshTokenRepository.revokeAllForUser(userId, now);
        }
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(email).ifPresent(user -> {
            Instant now = clock.instant();
            passwordResetTokenRepository.invalidateAllForUser(user.getId(), now);
            String rawToken = TokenUtil.generateToken();
            PasswordResetToken token = new PasswordResetToken();
            token.setUser(user);
            token.setTokenHash(TokenUtil.sha256Hex(rawToken));
            token.setExpiresAt(now.plus(authProperties.passwordResetTokenTtl()));
            passwordResetTokenRepository.save(token);
            if (authProperties.logTokens()) {
                log.info("DEV password reset token for {}: {}", email, rawToken);
            }
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        Instant now = clock.instant();
        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(TokenUtil.sha256Hex(request.token()))
                .orElseThrow(() -> new ApiException(ErrorCode.BAD_REQUEST, "Invalid or expired reset token"));
        if (!token.isUsable(now)) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "Invalid or expired reset token");
        }
        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        token.setUsedAt(now);
        passwordResetTokenRepository.save(token);
        refreshTokenRepository.revokeAllForUser(user.getId(), now);
    }

    @Override
    @Transactional
    public void activateAccount(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "Activation token is required");
        }
        Instant now = clock.instant();
        AccountActivationToken token = activationTokenRepository.findByTokenHash(TokenUtil.sha256Hex(rawToken))
                .orElseThrow(() -> new ApiException(ErrorCode.BAD_REQUEST, "Invalid or expired activation token"));
        if (!token.isUsable(now)) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "Invalid or expired activation token");
        }
        User user = token.getUser();
        user.setEmailVerifiedAt(now);
        userRepository.save(user);
        token.setUsedAt(now);
        activationTokenRepository.save(token);
    }

    @Override
    @Transactional(readOnly = true)
    public UserSummaryResponse currentUser(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return userMapper.toSummary(user);
    }

    private AuthSessionResult loginForType(LoginRequest request, UserType expectedType, String ip, String userAgent) {
        Instant now = clock.instant();
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(email)
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));

        if (user.getUserType() != expectedType) {
            throw new AuthenticationFailedException("Invalid email or password");
        }
        if (!user.isActive()) {
            throw new AuthenticationFailedException(ErrorCode.ACCOUNT_DISABLED, "Account is disabled");
        }
        if (user.isLocked(now)) {
            throw new AuthenticationFailedException(ErrorCode.ACCOUNT_LOCKED, "Account is temporarily locked");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);
            if (attempts >= authProperties.maxFailedAttempts()) {
                user.setLockedUntil(now.plus(authProperties.lockoutDuration()));
            }
            userRepository.save(user);
            throw new AuthenticationFailedException("Invalid email or password");
        }
        if (authProperties.requireVerifiedEmail() && !user.isEmailVerified()) {
            throw new AuthenticationFailedException(ErrorCode.ACCOUNT_DISABLED, "Email verification required");
        }

        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(now);
        userRepository.save(user);

        return createSession(user, UUID.randomUUID(), ip, userAgent);
    }

    private AuthSessionResult createSession(User user, UUID familyId, String ip, String userAgent) {
        Instant now = clock.instant();
        UserPrincipal principal = UserPrincipal.from(user, now);
        String accessToken = jwtService.generateAccessToken(principal);

        String rawRefreshToken = TokenUtil.generateToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(TokenUtil.sha256Hex(rawRefreshToken));
        refreshToken.setFamilyId(familyId);
        refreshToken.setExpiresAt(now.plus(jwtProperties.refreshTokenTtl()));
        refreshToken.setIp(ip);
        refreshToken.setUserAgent(userAgent != null && userAgent.length() > 255 ? userAgent.substring(0, 255) : userAgent);
        refreshTokenRepository.save(refreshToken);

        AuthResponse response = new AuthResponse(accessToken, jwtService.accessTokenTtlSeconds(), userMapper.toSummary(user));
        return new AuthSessionResult(response, rawRefreshToken);
    }

    private void issueActivationToken(User user) {
        Instant now = clock.instant();
        String rawToken = TokenUtil.generateToken();
        AccountActivationToken token = new AccountActivationToken();
        token.setUser(user);
        token.setTokenHash(TokenUtil.sha256Hex(rawToken));
        token.setExpiresAt(now.plus(authProperties.activationTokenTtl()));
        activationTokenRepository.save(token);
        if (authProperties.logTokens()) {
            log.info("DEV activation token for {}: {}", user.getEmail(), rawToken);
        }
    }
}
