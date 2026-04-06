package com.gymapp.gym_backend.service;

import com.gymapp.gym_backend.entity.GymSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface GymSessionService {

    GymSession createSession(
            LocalDateTime start,
            LocalDateTime end,
            int capacity
    );

    Page<GymSession> getAllSessions(Pageable pageable);
    void closeSession(Long sessionId);
    void openSession(Long sessionId);
}
