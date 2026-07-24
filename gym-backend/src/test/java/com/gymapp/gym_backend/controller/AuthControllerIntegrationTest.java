package com.gymapp.gym_backend.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void register_createsUser_whenRequestIsValid() throws Exception {
        String requestBody = """
                {
                    "name": "Tony",
                    "lastName": "Maragkou",
                    "email": "tony.maragkou@example.com",
                    "telephone": "1234567890",
                    "password": "SecurePass123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("tony.maragkou@example.com"))
                .andExpect(jsonPath("$.role").value("MEMBER"));
    }

    @Test
    void login_returnsToken_whenCredentialsAreCorrect() throws Exception {
        registerTestUser("george.pap@example.com", "SecurePass123");

        String loginBody = """
                {
                    "email": "george.pap@example.com",
                    "password": "SecurePass123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void login_returnsUnauthorized_whenPasswordIsWrong() throws Exception {
        registerTestUser("wrong.pass@example.com", "SecurePass123");

        String loginBody = """
                {
                    "email": "wrong.pass@example.com",
                    "password": "incorrectPassword"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody))
                .andExpect(status().isUnauthorized());
    }

    private void registerTestUser(String email, String password) throws Exception {
        String body = String.format("""
                {
                    "name": "Test",
                    "lastName": "User",
                    "email": "%s",
                    "telephone": "1234567890",
                    "password": "%s"
                }
                """, email, password);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void register_returnsBadRequest_whenEmailIsBlank() throws Exception {
        String invalidBody = """
            {
                "name": "Test",
                "lastName": "User",
                "email": "",
                "telephone": "1234567890",
                "password": "SecurePass123"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }
}
