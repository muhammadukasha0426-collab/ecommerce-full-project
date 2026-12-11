package com.mehraab.ecommerce.security;

import com.mehraab.ecommerce.constants.SecurityConstants;
import com.mehraab.ecommerce.dto.response.common.ErrorResponse;
import com.mehraab.ecommerce.enums.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Builds and writes the standard error envelope; shared by MVC advices and servlet-filter handlers. */
@Component
public class ErrorResponseFactory {

    private final ObjectMapper objectMapper;

    public ErrorResponseFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ErrorResponse build(ErrorCode code, String message, HttpServletRequest request,
                               List<ErrorResponse.FieldErrorDetail> details) {
        Object requestId = request.getAttribute(SecurityConstants.MDC_REQUEST_ID);
        return ErrorResponse.of(code.name(), message, code.status().value(), details,
                request.getRequestURI(), requestId == null ? null : requestId.toString());
    }

    public void write(HttpServletResponse response, HttpServletRequest request, ErrorCode code, String message)
            throws IOException {
        ErrorResponse body = build(code, message, request, List.of());
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
