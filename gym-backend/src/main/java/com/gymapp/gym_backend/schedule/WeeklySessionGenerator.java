package com.gymapp.gym_backend.schedule;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.SessionTemplate;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.repository.SessionTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class WeeklySessionGenerator {

    private final GymSessionRepository sessionRepository;
    private final SessionTemplateRepository templateRepository;

    private final Clock clock;

    @Value("${gym.session.default-capacity:6}")
    private int defaultCapacity;

    public WeeklySessionGenerator(
            GymSessionRepository sessionRepository,
            SessionTemplateRepository templateRepository,
            Clock clock
    ) {
        this.sessionRepository = sessionRepository;
        this.templateRepository = templateRepository;
        this.clock = clock;
    }

    @Scheduled(cron = "${gym.scheduler.cron}", zone = "${gym.scheduler.timezone}")
    @Transactional
    public void scheduledGeneration() {
        generateNextWeek();
    }

    // Runs once, automatically, every time the app starts up.
    // Backfills any days remaining in the CURRENT week in case the
    // Sunday 00:00 scheduled job didn't run
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        generateCurrentWeek();
    }

    @Transactional
    public void generateNextWeek() {
        generateNextWeek(defaultCapacity);
    }

    @Transactional
    public void generateNextWeek(int capacity) {

        LocalDate nextMonday = LocalDate.now(clock)
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        // Read template from DATABASE instead of hardcoded file
        List<SessionTemplate> templates = templateRepository.findAll();

        for (SessionTemplate template : templates) {
            LocalDate date = nextMonday.with(template.getDayOfWeek());
            createSessionIfMissing(template, date, capacity);
        }
    }
    @Transactional
    public void generateCurrentWeek() {
        generateCurrentWeek(defaultCapacity);
    }

    @Transactional
    public void generateCurrentWeek(int capacity) {

        LocalDate today = LocalDate.now(clock);
        DayOfWeek todayDow = today.getDayOfWeek();

        // Gym is closed Sundays — nothing to backfill, next week's
        // sessions are handled by the normal Sunday 00:00 scheduled run.
        if(todayDow == DayOfWeek.SUNDAY) {
            return;
        }

        List<SessionTemplate> templates = templateRepository.findAll();

        for (SessionTemplate template : templates) {
            // Only fill in days from today onward — never touch days already past
            if (template.getDayOfWeek().getValue() < todayDow.getValue()) {
                continue;
            }
            LocalDate date = today.with(TemporalAdjusters.nextOrSame(template.getDayOfWeek()));
            createSessionIfMissing(template, date, capacity);
        }
    }

    // Shared by generateNextWeek and generateCurrentWeek — one place
    // that owns "how a session gets created from a template".
    private void createSessionIfMissing(SessionTemplate template, LocalDate date, int capacity) {
        LocalDateTime start = date.atTime(template.getStartHour(), 0);
        LocalDateTime end = date.atTime(template.getEndHour(), 0);

        boolean exists = sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(end, start);

        if (exists) return;

        GymSession session = new GymSession(start, end, capacity);
        session.setStatus(GymSessionStatus.OPEN);
        sessionRepository.save(session);
    }
}