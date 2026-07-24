package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.Role;
import com.gymapp.gym_backend.repository.SessionTemplateRepository;
import com.gymapp.gym_backend.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class SessionTemplateControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionTemplateRepository templateRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String ADD_TEMPLATE_BODY = """
        {
            "dayOfWeek": "MONDAY",
            "startHour": 9,
            "endHour": 10
        }
        """;

    @Test
    void addTemplate_returnsUnauthorized_whenNoTokenProvided() throws Exception {
        mockMvc.perform(post("/api/templates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ADD_TEMPLATE_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addTemplate_returnsForbidden_whenUserIsMember() throws Exception {
        String token = registerAndLogin("member@example.com", "SecurePass123", Role.MEMBER);

        mockMvc.perform(post("/api/templates")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(ADD_TEMPLATE_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void addTemplate_succeeds_whenUserIsAdmin() throws Exception {
        String token = registerAndLogin("admin@example.com", "SecurePass123", Role.ADMIN);

        mockMvc.perform(post("/api/templates")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADD_TEMPLATE_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void removeTemplate_returnsBadRequest_whenTemplateDoesNotExist() throws Exception {
        String token = registerAndLogin("admin2@example.com", "SecurePass123", Role.ADMIN);

        mockMvc.perform(delete("/api/templates/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    private String registerAndLogin(String email, String password, Role role) throws Exception {
        User user = new User("Test", "User", email, "1234567890",
                passwordEncoder.encode(password), role);
        userRepository.save(user);

        String loginBody = String.format("""
                {
                    "email": "%s",
                    "password": "%s"
                }
                """, email, password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }
}
