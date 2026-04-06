package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.SessionTemplate;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.BookingRepository;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.repository.SessionTemplateRepository;
import com.gymapp.gym_backend.schedule.WeeklySessionGenerator;
import com.gymapp.gym_backend.service.SessionTemplateService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class SessionTemplateServiceImpl implements SessionTemplateService {

    private final SessionTemplateRepository templateRepository;
    private final GymSessionRepository sessionRepository;
    private final BookingRepository bookingRepository;

    @Value("${gym.session.default-capacity:6}")
    private int defaultCapacity;

    public SessionTemplateServiceImpl(
            SessionTemplateRepository templateRepository,
            GymSessionRepository sessionRepository,
            BookingRepository bookingRepository
    ) {
        this.templateRepository = templateRepository;
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public List<SessionTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }

    @Override
    @Transactional
    public SessionTemplate addTemplate(DayOfWeek dayOfWeek, int startHour, int endHour) {

        // Prevent Sunday
        if (dayOfWeek == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Cannot add Sunday sessions - gym is closed on Sundays");
        }

        // Prevent duplicates
        if (templateRepository.existsByDayOfWeekAndStartHourAndEndHour(dayOfWeek, startHour, endHour)) {
            throw new IllegalArgumentException("This slot already exists in the template");
        }

        // Validate hours
        if (startHour >= endHour) {
            throw new IllegalArgumentException("Start hour must be before end hour");
        }

        if (startHour < 0 || endHour > 23) {
            throw new IllegalArgumentException("Hours must be between 0 and 23");
        }

        // Save template to DB
        SessionTemplate template = new SessionTemplate(dayOfWeek, startHour, endHour);
        templateRepository.save(template);
        SessionTemplate savedTemplate = templateRepository.save(template);

        // Check if this day is still coming this week
        LocalDate today = LocalDate.now();
        DayOfWeek currentDayOfWeek = today.getDayOfWeek();

        // Only create session if the template day is TODAY or LATER this week
        // AND we haven't reached Sunday yet
        if (currentDayOfWeek != DayOfWeek.SUNDAY &&
        dayOfWeek.getValue() >= currentDayOfWeek.getValue()) {

            // Find the date of this day in the current week
            LocalDate sessionDate = today.with(TemporalAdjusters.nextOrSame(dayOfWeek));

            // Make sure it's still in the current week (before next Monday)
            LocalDate nextMonday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));

            if (sessionDate.isBefore(nextMonday)) {
                // Create the session for this week only
                LocalDateTime startTime = sessionDate.atTime(startHour, 0);
                LocalDateTime endTime = sessionDate.atTime(endHour, 0);

                // Check if session doesn't already exist
                if (!sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(endTime, startTime)) {
                    GymSession session = new GymSession();
                    session.setStartTime(startTime);
                    session.setEndTime(endTime);
                    session.setCapacity(defaultCapacity);
                    session.setStatus(GymSessionStatus.OPEN);
                    sessionRepository.save(session);
                }
            }
        }

        return template;
    }

    @Override
    @Transactional
    public void removeTemplate(Long templateId) {

        SessionTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        // Find all sessions for NEXT WEEK that match this template
        LocalDate today = LocalDate.now();
        LocalDate nextMonday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate nextSunday = nextMonday.plusDays(6);

        //Find the matching day next week
        LocalDate targetDate = nextMonday;
        while (!targetDate.getDayOfWeek().equals(template.getDayOfWeek()) &&
            targetDate.isBefore(nextSunday.plusDays(1))) {
            targetDate = targetDate.plusDays(1);
        }

        // If found the matching day next week
        if (targetDate.getDayOfWeek().equals(template.getDayOfWeek()) &&
            !targetDate.isAfter(nextSunday)) {

            LocalDateTime targetStart = targetDate.atTime(template.getStartHour(), 0);
            LocalDateTime targetEnd = targetDate.atTime(template.getEndHour(), 0);

            //Find the session
            sessionRepository.findByStartTimeAndEndTime(targetStart,targetEnd)
                    .ifPresent(session -> {
                        //Cancel all active bookings for this session
                        List<Booking> activeBookings = bookingRepository.findByGymSessionAndStatus(session,BookingStatus.ACTIVE);

                        for (Booking booking : activeBookings) {
                            booking.setStatus(BookingStatus.CANCELLED);
                            booking.setCancelledAt(LocalDateTime.now());
                            bookingRepository.save(booking);
                        }

                        //Delete the session
                        sessionRepository.delete(session);
                    });
        }

        //Remove template from DB
        templateRepository.delete(template);
    }
}
