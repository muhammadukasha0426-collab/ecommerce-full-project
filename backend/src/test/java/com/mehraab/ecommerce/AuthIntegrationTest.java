package com.mehraab.ecommerce;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.constants.RoleCodes;
import com.mehraab.ecommerce.dto.request.auth.LoginRequest;
import com.mehraab.ecommerce.dto.request.auth.RegisterRequest;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.repository.role.RoleRepository;
import com.mehraab.ecommerce.repository.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest extends PostgresIntegrationBase {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedStaffIfMissing() {
        if (!userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull("admin@mehraab.test")) {
            Role superAdmin = roleRepository.findByCode(RoleCodes.SUPER_ADMIN).orElseThrow();
            User staff = new User();
            staff.setEmail("admin@mehraab.test");
            staff.setPasswordHash(passwordEncoder.encode("StrongPass#2026"));
            staff.setFirstName("Test");
            staff.setLastName("Admin");
            staff.setUserType(UserType.STAFF);
            staff.setActive(true);
            staff.getRoles().add(superAdmin);
            userRepository.save(staff);
        }
    }

    @Test
    void customerRegisterLoginRefreshRotationAndRbac() throws Exception {
        RegisterRequest register = new RegisterRequest(
                "Ayesha", "Khan", "ayesha@example.com", "+923001234567", "StrongPass#2026");

        MvcResult regResult = mockMvc.perform(post(ApiPaths.AUTH + "/customer/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(cookie().exists("mehraab_rt"))
                .andReturn();

        Cookie firstRefreshCookie = regResult.getResponse().getCookie("mehraab_rt");
        assertThat(firstRefreshCookie).isNotNull();
        assertThat(firstRefreshCookie.isHttpOnly()).isTrue();

        JsonNode regJson = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String customerToken = regJson.path("data").path("accessToken").asText();

        // Customer can access own profile
        mockMvc.perform(get(ApiPaths.STORE + "/account/profile")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("ayesha@example.com"));

        // Customer is forbidden from admin endpoints
        mockMvc.perform(get(ApiPaths.ADMIN + "/staff")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));

        // Refresh rotation issues a new cookie and invalidates the old one
        MvcResult refreshResult = mockMvc.perform(post(ApiPaths.AUTH + "/refresh")
                        .cookie(firstRefreshCookie))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("mehraab_rt"))
                .andReturn();

        Cookie rotatedCookie = refreshResult.getResponse().getCookie("mehraab_rt");
        assertThat(rotatedCookie).isNotNull();
        assertThat(rotatedCookie.getValue()).isNotEqualTo(firstRefreshCookie.getValue());

        // Reusing the old refresh token revokes the family
        mockMvc.perform(post(ApiPaths.AUTH + "/refresh")
                        .cookie(firstRefreshCookie))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHENTICATED"));
    }

    @Test
    void adminLoginAndUnauthorizedAccess() throws Exception {
        // Unauthenticated request to protected endpoint returns 401
        mockMvc.perform(get(ApiPaths.ADMIN + "/staff"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHENTICATED"));

        // Invalid credentials return 401
        mockMvc.perform(post(ApiPaths.AUTH + "/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@mehraab.test", "wrong"))))
                .andExpect(status().isUnauthorized());

        // Valid admin login succeeds and can list roles
        MvcResult loginResult = mockMvc.perform(post(ApiPaths.AUTH + "/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("admin@mehraab.test", "StrongPass#2026"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.userType").value("STAFF"))
                .andReturn();

        String adminToken = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        mockMvc.perform(get(ApiPaths.ADMIN + "/roles")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void validationErrorsReturnStandardEnvelope() throws Exception {
        RegisterRequest invalid = new RegisterRequest("", "", "not-an-email", "123", "weak");

        mockMvc.perform(post(ApiPaths.AUTH + "/customer/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.details").isArray());
    }
}
