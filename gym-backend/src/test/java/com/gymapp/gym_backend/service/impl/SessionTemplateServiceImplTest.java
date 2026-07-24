package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.SessionTemplate;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.repository.BookingRepository;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.repository.SessionTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SessionTemplateServiceImplTest {

    @Mock
    private SessionTemplateRepository templateRepository;

    @Mock
    private GymSessionRepository sessionRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private Clock clock;

    @InjectMocks
    private SessionTemplateServiceImpl service;

    @Test
    void addTemplate_throwsException_whenDayIsSunday() {
        assertThatThrownBy(() ->
                service.addTemplate(DayOfWeek.SUNDAY, 9, 10)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sunday");
    }

    @Test
    void addTemplate_throwsException_whenSlotAlreadyExists() {
        when(templateRepository.existsByDayOfWeekAndStartHourAndEndHour(DayOfWeek.MONDAY, 9, 10))
                .thenReturn(true);

        assertThatThrownBy(() ->
                service.addTemplate(DayOfWeek.MONDAY, 9, 10)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void addTemplate_throwsException_whenStartHourIsAfterEndHour() {
        assertThatThrownBy(()->
                service.addTemplate(DayOfWeek.MONDAY,10, 9)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start hour must be before end hour");
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 10",
            "9, 24"
    })
    void addTemplate_throwsException_whenHoursOutOfRange(int startHour, int endHour) {
        assertThatThrownBy(() ->
                service.addTemplate(DayOfWeek.MONDAY, startHour, endHour)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Hours must be between 0 and 23");
    }

    @Test
    void addTemplate_createsSessionThisWeek_whenDayIsTodayOrLater() {
        // Arrange — pretend "today" is Monday, July 20, 2026
        Instant fixedInstant = LocalDate.of(2026, 7, 20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        when(sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(any(), any()))
                .thenReturn(false);

        // Act — template for MONDAY, same day as "today"
        service.addTemplate(DayOfWeek.MONDAY, 9, 10);

        // Assert — a session should have been created for this week
        verify(sessionRepository, times(1)).save(any(GymSession.class));
    }

    @Test
    void addTemplate_doesNotCreateSession_whenDayAlreadyPassedThisWeek() {
        // Arrange — "today" is Wednesday, July 22, 2026
        Instant fixedInstant = LocalDate.of(2026, 7, 22)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // Act — template for MONDAY, which already passed this week
        service.addTemplate(DayOfWeek.MONDAY, 9, 10);

        // Assert — no session should have been created
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void addTemplate_doesNotCreateDuplicateSession_whenSessionAlreadyExists() {
        // Arrange — "today" is Monday, July 20, 2026
        Instant fixedInstant = LocalDate.of(2026, 7, 20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        // A session already exists for this exact slot
        when(sessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(any(), any()))
                .thenReturn(true);

        // Act
        service.addTemplate(DayOfWeek.MONDAY, 9, 10);

        // Assert - no duplicate session created
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void removeTemplate_throwsException_whenTemplateNotFound() {
        when(templateRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(()-> service.removeTemplate(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void removeTemplate_deletesTemplateOnly_whenNoMatchingSessionExists() {
        // Arrange
        SessionTemplate template = new SessionTemplate(DayOfWeek.MONDAY, 9, 10);
        when(templateRepository.findById(1L)).thenReturn(Optional.of(template));

        Instant fixedInstant = LocalDate.of(2026, 7, 20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        when(sessionRepository.findByStartTimeAndEndTime(any(),any()))
                .thenReturn(Optional.empty());

        // Act
        service.removeTemplate(1L);

        // Assert
        verify(templateRepository, times(1)).delete(template);
        verify(sessionRepository, never()).delete(any());
        verify(bookingRepository, never()).findByGymSessionAndStatus(any(), any());
    }

    @Test
    void removeTemplate_cancelsBookingsAndDeletesSession_whenMatchingSessionExists() {
        SessionTemplate template = new SessionTemplate(DayOfWeek.MONDAY, 9, 10);
        when(templateRepository.findById(1L)).thenReturn(Optional.of(template));

        Instant fixedInstant = LocalDate.of(2026, 7, 20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        when(sessionRepository.findByStartTimeAndEndTime(any(), any()))
                .thenReturn(Optional.of(session));

        Booking activeBooking1 = new Booking();
        Booking activeBooking2 = new Booking();
        when(bookingRepository.findByGymSessionAndStatus(session, BookingStatus.ACTIVE))
                .thenReturn(List.of(activeBooking1, activeBooking2));

        service.removeTemplate(1L);

        assertThat(activeBooking1.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(activeBooking2.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(activeBooking1.getCancelledAt()).isNotNull();
        verify(sessionRepository, times(1)).delete(session);
        verify(templateRepository, times(1)).delete(template);
    }
}
