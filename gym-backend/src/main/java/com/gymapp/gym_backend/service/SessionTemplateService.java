package com.gymapp.gym_backend.service;

import com.gymapp.gym_backend.entity.SessionTemplate;

import java.time.DayOfWeek;
import java.util.List;

public interface SessionTemplateService {
    List<SessionTemplate> getAllTemplates();
    SessionTemplate addTemplate(DayOfWeek dayOfWeek, int startHour, int endHour);
    void removeTemplate(Long id);
}
