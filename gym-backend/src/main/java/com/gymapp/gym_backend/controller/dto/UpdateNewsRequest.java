package com.gymapp.gym_backend.controller.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateNewsRequest(String title, String content) {}
