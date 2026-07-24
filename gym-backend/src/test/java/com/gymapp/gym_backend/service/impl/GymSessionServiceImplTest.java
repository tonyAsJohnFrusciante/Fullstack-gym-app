package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.BookingRepository;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GymSessionServiceImplTest {

    @Mock
    private GymSessionRepository gymSessionRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private GymSessionServiceImpl service;

    @Test
    void createSession_throwsException_whenEndIsNotAfterStart() {
        LocalDateTime start = LocalDateTime.of(2026, 7, 22, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 7, 22, 9, 0);

        assertThatThrownBy(()->
                service.createSession(start, end, 6))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("End time must be after start time");
    }

    @Test
    void createSession_throwsException_whenOverlapsExistingSession() {
        LocalDateTime start = LocalDateTime.of(2026, 7, 22, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 7, 22, 10, 0);

        when(gymSessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(end, start))
                .thenReturn(true);

        assertThatThrownBy(()->
                service.createSession(start, end, 6))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("overlaps");
    }

    @Test
    void createSession_savesAndReturnsSession_whenValid() {
        LocalDateTime start = LocalDateTime.of(2026, 7, 22, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 7, 22, 10, 0);

        when(gymSessionRepository.existsByStartTimeLessThanAndEndTimeGreaterThan(end, start))
                .thenReturn(false);

        GymSession savedSession = new GymSession(start, end, 6);
        when(gymSessionRepository.save(any(GymSession.class)))
                .thenReturn(savedSession);

        GymSession result = service.createSession(start, end, 6);

        assertThat(result).isEqualTo(savedSession);
        verify(gymSessionRepository, times(1)).save(any(GymSession.class));
    }

    @Test
    void closeSession_throwsException_whenSessionNotFound() {
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->
                service.closeSession(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Session not found");
    }

    @Test
    void closeSession_cancelsActiveBookingsAndClosesSession() {
        GymSession session = new GymSession();
        session.setStatus(GymSessionStatus.OPEN);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        Booking booking1 = new Booking();
        Booking booking2 = new Booking();
        List<Booking> activeBookings = List.of(booking1, booking2);
        when(bookingRepository.findByGymSessionAndStatus(session, BookingStatus.ACTIVE))
                .thenReturn(activeBookings);

        service.closeSession(1L);

        verify(bookingRepository, times(1)).deleteAll(activeBookings);
        assertThat(session.getStatus()).isEqualTo(GymSessionStatus.CLOSED);
        verify(gymSessionRepository, times(1)).save(session);
    }

    @Test
    void openSession_throwsException_whenSessionNotFound() {
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->
                service.openSession(1l))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Session not found");
    }

    @Test
    void openSession_setsStatusToOpen() {
        GymSession session = new GymSession();
        session.setStatus(GymSessionStatus.CLOSED);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        service.openSession(1L);
        assertThat(session.getStatus()).isEqualTo(GymSessionStatus.OPEN);
    }
}
