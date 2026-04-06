package com.gymapp.gym_backend.schedule;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.SessionTemplate;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.repository.SessionTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class WeeklySessionGenerator {

    private final GymSessionRepository sessionRepository;
    private final SessionTemplateRepository templateRepository;

    @Value("${gym.session.default-capacity:6}")
    private int defaultCapacity;

    public WeeklySessionGenerator(
            GymSessionRepository sessionRepository,
            SessionTemplateRepository templateRepository
    ) {
        this.sessionRepository = sessionRepository;
        this.templateRepository = templateRepository;
    }

    @Scheduled(cron = "${gym.scheduler.cron}", zone = "${gym.scheduler.timezone}")
    @Transactional
    public void scheduledGeneration() {
        generateNextWeek();
    }

    @Transactional
    public void generateNextWeek() {
        generateNextWeek(defaultCapacity);
    }

    @Transactional
    public void generateNextWeek(int capacity) {

        LocalDate nextMonday = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        // Read template from DATABASE instead of hardcoded file
        List<SessionTemplate> templates = templateRepository.findAll();

        for (SessionTemplate template : templates) {
            LocalDate date = nextMonday.with(template.getDayOfWeek());
            LocalDateTime start = date.atTime(template.getStartHour(), 0);
            LocalDateTime end = date.atTime(template.getEndHour(), 0);

            // Force timezone to Europe/Athens
            ZoneId zoneId = ZoneId.of("Europe/Athens");
            start = start.atZone(zoneId).toLocalDateTime();
            end = end.atZone(zoneId).toLocalDateTime();

            // Skip if already exists
            boolean exists = sessionRepository
                    .existsByStartTimeLessThanAndEndTimeGreaterThan(end, start);
            if (exists) continue;

            GymSession session = new GymSession(start, end, capacity);
            session.setStatus(GymSessionStatus.OPEN);
            sessionRepository.save(session);
        }
    }
}