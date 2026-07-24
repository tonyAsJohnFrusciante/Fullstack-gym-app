package com.gymapp.gym_backend.schedule;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.SessionTemplate;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.repository.SessionTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WeeklySessionGeneratorTest {

    @Mock
    private GymSessionRepository sessionRepository;

    @Mock
    private SessionTemplateRepository templateRepository;

    @Mock
    private Clock clock;

    @InjectMocks
    private WeeklySessionGenerator generator;

    @Test
    void generateCurrentWeek_doesNothing_whenTodayIsSunday() {
        Instant fixedInstant = LocalDate.of(2026, 7, 19)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        generator.generateCurrentWeek(6);
        verifyNoInteractions(templateRepository);
        verifyNoInteractions(sessionRepository);
    }

    @Test
    void generateCurrentWeek_onlyCreatesSessions_forTodayAndLaterDays() {
        // "today" = Wednesday, July 22, 2026
        Instant fixedInstant = LocalDate.of(2026, 7, 22)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        SessionTemplate  mondayTemplate = new SessionTemplate(DayOfWeek.MONDAY, 9, 10);
        SessionTemplate wednesdayTemplate = new SessionTemplate(DayOfWeek.WEDNESDAY, 9, 10);
        SessionTemplate fridayTemplate = new SessionTemplate(DayOfWeek.FRIDAY, 9, 10);

        when(templateRepository.findAll())
                .thenReturn(List.of(mondayTemplate, wednesdayTemplate, fridayTemplate));

        when(sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(any(), any()))
                .thenReturn(false);

        generator.generateCurrentWeek(6);

        // Only Wednesday and Friday should have been checked/created — Monday skipped entirely
        verify(sessionRepository, times(2))
                .existsByStartTimeLessThanAndEndTimeGreaterThan(any(), any());
        verify(sessionRepository, times(2)).save(any(GymSession.class));
    }

    @Test
    void generateCurrentWeek_skipsSession_whenAlreadyExists() {
        // "today" = Wednesday, July 22, 2026
        Instant fixedInstant = LocalDate.of(2026, 7, 22)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        SessionTemplate wednesdayTemplate = new SessionTemplate(DayOfWeek.WEDNESDAY, 9, 10);
        when(templateRepository.findAll()).thenReturn(List.of(wednesdayTemplate));

        when(sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(any(), any()))
                .thenReturn(true); // already exists

        generator.generateCurrentWeek(6);

        verify(sessionRepository, never()).save(any());
    }

    @Test
    void generateNextWeek_createsSessionsForNextWeek_forAllTemplates() {
        // "today" = Wednesday, July 22, 2026
        Instant fixedInstant = LocalDate.of(2026, 7, 22)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        SessionTemplate mondayTemplate = new SessionTemplate(DayOfWeek.MONDAY, 9, 10);
        SessionTemplate fridayTemplate = new SessionTemplate(DayOfWeek.FRIDAY, 15, 16);

        when(templateRepository.findAll())
                .thenReturn(List.of(mondayTemplate, fridayTemplate));

        when(sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(any(),any()))
                .thenReturn(false);

        generator.generateNextWeek(6);

        verify(sessionRepository, times(2)).save(any(GymSession.class));
    }
}
