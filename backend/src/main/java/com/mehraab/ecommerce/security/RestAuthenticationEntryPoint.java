package com.mehraab.ecommerce.security;

import com.mehraab.ecommerce.constants.SecurityConstants;
import com.mehraab.ecommerce.enums.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/** 401 for unauthenticated requests: TOKEN_EXPIRED when the presented token expired, else UNAUTHENTICATED. */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ErrorResponseFactory errors;

    public RestAuthenticationEntryPoint(ErrorResponseFactory errors) {
        this.errors = errors;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        ErrorCode code = request.getAttribute(SecurityConstants.ATTR_AUTH_ERROR) == ErrorCode.TOKEN_EXPIRED
                ? ErrorCode.TOKEN_EXPIRED : ErrorCode.UNAUTHENTICATED;
        String message = code == ErrorCode.TOKEN_EXPIRED
                ? "Access token has expired" : "Authentication is required to access this resource";
        response.setHeader("WWW-Authenticate", "Bearer");
        errors.write(response, request, code, message);
    }
}
