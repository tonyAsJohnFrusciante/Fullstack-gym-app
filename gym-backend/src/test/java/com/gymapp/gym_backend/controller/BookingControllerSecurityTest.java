package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.entity.enums.Role;
import com.gymapp.gym_backend.repository.GymSessionRepository;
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

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class BookingControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GymSessionRepository gymSessionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void bookSession_returnsUnauthorized_whenNoTokenProvided() throws Exception {
        GymSession session = createOpenSession();

        mockMvc.perform(post("/api/bookings/" + session.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bookSession_returnsForbidden_whenUserIsAdmin() throws Exception {
        GymSession session = createOpenSession();
        String token = registerAndLogin("admin@example.com", "SecurePass123", Role.ADMIN);

        mockMvc.perform(post("/api/bookings/" + session.getId())
                  .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void bookSession_succeeds_whenUserIsMember() throws Exception {
        GymSession session = createOpenSession();
        String token = registerAndLogin("member@example.com", "SecurePass123", Role.MEMBER);

        mockMvc.perform(post("/api/bookings/" + session.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void cancelMyBooking_whenBookingDoesNotExist() throws Exception {
        String token = registerAndLogin("member2@example.com", "SecurePass123", Role.MEMBER);

        mockMvc.perform(delete("/api/bookings/9999")
                    .header("Authorization", "Bearer "+ token))
                .andExpect(status().isBadRequest());
    }

    private GymSession createOpenSession() {
        GymSession session = new GymSession(
                LocalDateTime.now().plusDays(2).withHour(9).withMinute(0),
                LocalDateTime.now().plusDays(2).withHour(10).withMinute(0),
                6
        );
        session.setStatus(GymSessionStatus.OPEN);
        return gymSessionRepository.save(session);
    }

    private String registerAndLogin(String email, String password, Role role) throws Exception{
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
