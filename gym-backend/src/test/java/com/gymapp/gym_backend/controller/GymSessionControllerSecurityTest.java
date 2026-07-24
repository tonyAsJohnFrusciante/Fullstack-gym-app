package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.Role;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class GymSessionControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String CREATE_SESSION_BODY = """
            {
                "startTime": "2026-08-03T09:00:00",
                "endTime": "2026-08-03T10:00:00",
                "capacity": 6
            }
            """;
    @Test
    void createSession_returnsUnauthorized_whenNoTokenProvided() throws Exception {
        mockMvc.perform(post("/api/sessions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(CREATE_SESSION_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createSession_returnsForbidden_whenUserIsMember() throws Exception {
        String token = registerAndLogin("member@example.com", "SecurePass123", Role.MEMBER);

        mockMvc.perform(post("/api/sessions")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(CREATE_SESSION_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void createSession_succeeds_whenUserIsAdmin() throws Exception {
        String token = registerAndLogin("admin@example.com", "SecurePass123", Role.ADMIN);

        mockMvc.perform(post("/api/sessions")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(CREATE_SESSION_BODY))
                .andExpect(status().isOk());
    }

    private String registerAndLogin(String email, String password, Role role) throws Exception {
        // Bypass /api/auth/register on purpose — it always assigns Role.MEMBER,
        // so an ADMIN test user has to be inserted directly.
        User user = new User("Test", "User", email, "1234567890", passwordEncoder.encode(password), role);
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

        String responseBody = result.getResponse().getContentAsString();
        return JsonPath.read(responseBody, "$.token");
    }
}
