package com.gymapp.gym_backend.controller;


import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class BookingFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullBookingLifecycle_registerLoginBookViewCancel() throws Exception {

        // Register a MEMBER
        String registerBody = """
                {
                    "name": "Test",
                    "lastName": "User",
                    "email": "test.user@example.com",
                    "telephone": 1234567890,
                    "password": "SecurePass123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerBody))
                .andDo(print())
                .andExpect(status().isOk());

        // Login as that MEMBER, extract token
        String memberToken = login("test.user@example.com", "SecurePass123");

        // Login as the seeded ADMIN, so ADMIN can create a session
        String adminToken = login("admin@gym.com", "admin123");

        // Create session two days out
        String start = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withNano(0)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String end = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withNano(0)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        String createSessionBody = String.format("""
                {
                    "startTime": "%s",
                    "endTime": "%s",
                    "capacity": 6
                }
                """, start, end);

        MvcResult createResult = mockMvc.perform(post("/api/sessions")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(createSessionBody))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        Integer sessionId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

        // Member books that session
        MvcResult bookResult = mockMvc.perform(post("/api/bookings/" + sessionId)
                    .header("Authorization", "Bearer "+ memberToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        Integer bookingId = JsonPath.read(bookResult.getResponse().getContentAsString(), "$.bookingId");

        //Member's booking list shows exactly this booking
        mockMvc.perform(get("/api/bookings")
                    .header("Authorization", "Bearer " + memberToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].bookingId").value(bookingId));

        // Member cancels the booking
        mockMvc.perform(delete("/api/bookings/" + bookingId)
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isNoContent());

        // Booking list is now empty

        mockMvc.perform(get("/api/bookings")
                    .header("Authorization", "Bearer " + memberToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    private String login(String email, String password) throws Exception {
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
