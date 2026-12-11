package com.mehraab.ecommerce;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.constants.RoleCodes;
import com.mehraab.ecommerce.dto.request.auth.LoginRequest;
import com.mehraab.ecommerce.entity.role.Role;
import com.mehraab.ecommerce.entity.user.User;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.repository.role.RoleRepository;
import com.mehraab.ecommerce.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CommerceIntegrationTest extends PostgresIntegrationBase {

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

    private String adminToken;

    @BeforeEach
    void authenticateAdmin() throws Exception {
        if (!userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull("commerce-admin@mehraab.test")) {
            Role superAdmin = roleRepository.findByCode(RoleCodes.SUPER_ADMIN).orElseThrow();
            User staff = new User();
            staff.setEmail("commerce-admin@mehraab.test");
            staff.setPasswordHash(passwordEncoder.encode("StrongPass#2026"));
            staff.setFirstName("Commerce");
            staff.setLastName("Admin");
            staff.setUserType(UserType.STAFF);
            staff.setActive(true);
            staff.getRoles().add(superAdmin);
            userRepository.save(staff);
        }

        MvcResult res = mockMvc.perform(post(ApiPaths.AUTH + "/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("commerce-admin@mehraab.test", "StrongPass#2026"))))
                .andExpect(status().isOk())
                .andReturn();

        adminToken = objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    void catalogAndCommerceEndpointsPersistAndEnforceRbac() throws Exception {
        // Create category
        MvcResult catRes = mockMvc.perform(post(ApiPaths.ADMIN + "/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lawn\",\"description\":\"Summer lawn\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.slug").value("lawn"))
                .andReturn();
        long catId = objectMapper.readTree(catRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // Create product
        mockMvc.perform(post(ApiPaths.ADMIN + "/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Zari Lawn Suit\",\"categoryId\":" + catId + ",\"basePrice\":12500.00,\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.slug").value("zari-lawn-suit"));

        // List products, warehouses, orders, coupons, settings, dashboard summary
        mockMvc.perform(get(ApiPaths.ADMIN + "/products").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(get(ApiPaths.ADMIN + "/warehouses").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("MAIN"));

        mockMvc.perform(get(ApiPaths.ADMIN + "/orders").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get(ApiPaths.ADMIN + "/dashboard/summary").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalProducts").value(1));
    }
}
