package com.mehraab.ecommerce.service.auth;

import com.mehraab.ecommerce.dto.request.auth.ForgotPasswordRequest;
import com.mehraab.ecommerce.dto.request.auth.LoginRequest;
import com.mehraab.ecommerce.dto.request.auth.RegisterRequest;
import com.mehraab.ecommerce.dto.request.auth.ResetPasswordRequest;
import com.mehraab.ecommerce.dto.response.auth.AuthSessionResult;
import com.mehraab.ecommerce.dto.response.auth.UserSummaryResponse;

public interface AuthService {

    AuthSessionResult adminLogin(LoginRequest request, String ip, String userAgent);

    AuthSessionResult customerRegister(RegisterRequest request, String ip, String userAgent);

    AuthSessionResult customerLogin(LoginRequest request, String ip, String userAgent);

    AuthSessionResult refresh(String rawRefreshToken, String ip, String userAgent);

    void logout(String rawRefreshToken, Long userId);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void activateAccount(String rawToken);

    UserSummaryResponse currentUser(Long userId);
}
