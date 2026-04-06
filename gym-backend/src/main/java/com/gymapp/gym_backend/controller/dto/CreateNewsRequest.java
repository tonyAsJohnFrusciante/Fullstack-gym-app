package com.gymapp.gym_backend.controller.dto;

import jakarta.validation.constraints.NotNull;

public record CreateNewsRequest(

        @NotNull(message = "Title is required")
        String title,

        @NotNull(message = "Content is required")
        String content
) {}
