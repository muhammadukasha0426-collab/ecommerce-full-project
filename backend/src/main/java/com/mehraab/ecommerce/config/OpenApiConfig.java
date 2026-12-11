package com.mehraab.ecommerce.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI mehraabOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MEHRAAB E-Commerce API")
                        .version("v1")
                        .description("""
                                Backend API for the MEHRAAB premium Pakistani women's clothing platform.

                                **Authenticate**: call `POST /api/v1/auth/admin/login` (staff) or
                                `POST /api/v1/auth/customer/login`, copy `data.accessToken`, press **Authorize** and
                                paste the token. The refresh token is an HttpOnly cookie and is never shown in
                                the response body.

                                Errors use a common envelope: `{ success:false, error:{ code, message, status,
                                details[], path, requestId }, timestamp }`."""))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
