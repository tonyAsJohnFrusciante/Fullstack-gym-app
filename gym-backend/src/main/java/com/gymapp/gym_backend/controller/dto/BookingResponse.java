package com.gymapp.gym_backend.dto;

import com.gymapp.gym_backend.entity.Booking;
import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        Long sessionId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String userEmail,
        String userName,
        String userLastName
) {}