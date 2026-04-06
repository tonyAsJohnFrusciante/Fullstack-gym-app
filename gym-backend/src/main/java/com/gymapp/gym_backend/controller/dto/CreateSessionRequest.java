package com.gymapp.gym_backend.controller.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateSessionRequest(

        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in future")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        @Future(message = "End time must be in future")
        LocalDateTime endTime,

        @Min(value = 1, message = "Capacity must be at least 1")
        int capacity
) {}
