package com.gymapp.gym_backend.controller.dto;

import com.gymapp.gym_backend.entity.enums.GymSessionStatus;

import java.time.LocalDateTime;

public record GymSessionResponse(
        Long id,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int capacity,
        int bookedCount,
        int availableSpots,
        GymSessionStatus status
) {}
