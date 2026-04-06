package com.gymapp.gym_backend.controller.dto;

import java.time.LocalDateTime;

public record NewsResponse(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        String authorName
) {}
