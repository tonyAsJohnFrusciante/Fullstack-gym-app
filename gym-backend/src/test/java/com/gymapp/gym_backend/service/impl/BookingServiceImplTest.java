package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.exceptions.BusinessConflictException;
import com.gymapp.gym_backend.repository.BookingRepository;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private GymSessionRepository gymSessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Clock clock;

    @InjectMocks
    private BookingServiceImpl service;

    @Test
    void bookSession_throwsException_whenSessionNotFound() {
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->
                service.bookSession(1L,"user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("Session not found");
    }

    @Test
    void bookSession_throwsException_whenUserNotFound() {
        GymSession session = new GymSession();
        when(gymSessionRepository.findById(1L))
                .thenReturn(Optional.of(session));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void bookSession_throwsException_whenSessionAlreadyStarted() {
        // "now" = Wednesday, July 22, 2026, 10:00
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 10, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("already started or finished");
    }

    @Test
    void bookSession_throwsException_whenSessionNotOpen() {
        // "now" = Wednesday, July 22, 2026, 08:00 — before the session starts
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 8, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        session.setStatus(GymSessionStatus.CLOSED);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));


        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("not open for booking");
    }

    @Test
    void bookSession_throwsException_whenWithinCutoffWindow() {
        // closeMinutes isn't set by Spring in a unit test — set it manually via reflection
        ReflectionTestUtils.setField(service, "closeMinutes", 60);

        // "now" = Wednesday, July 22, 2026, 08:30 — only 30 min before a 09:00 session
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 8, 30)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        session.setStatus(GymSessionStatus.OPEN);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("close");
    }

    @Test
    void bookSession_throwsException_whenUserAlreadyHasBookingThatDay() {
        ReflectionTestUtils.setField(service, "closeMinutes", 60);

        // "now" well before the session, so earlier guard clauses pass
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 7, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        session.setStatus(GymSessionStatus.OPEN);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        when(bookingRepository.existsByUserAndGymSession(user, session))
                .thenReturn(false);
        when(bookingRepository.existsByUserAndGymSession_StartTimeBetween(any(), any(), any()))
                .thenReturn(true); // already has a booking that same day

        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("already have a booking for this day");
    }

    @Test
    void bookSession_throwsException_whenWeeklyLimitReached() {
        ReflectionTestUtils.setField(service, "closeMinutes", 60);

        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 7, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        session.setStatus(GymSessionStatus.OPEN);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        when(bookingRepository.existsByUserAndGymSession(user, session))
                .thenReturn(false);
        when(bookingRepository.existsByUserAndGymSession_StartTimeBetween(any(), any(), any()))
                .thenReturn(false); // no same-day conflict this time
        when(bookingRepository.countByUserAndGymSession_StartTimeBetweenAndStatus(any(), any(), any(), any()))
                .thenReturn(3L); // already at the cap
        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("up to 3 sessions per week");
    }

    @Test
    void bookSession_throwsException_whenSessionIsFull() {
        ReflectionTestUtils.setField(service, "closeMinutes", 60);

        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 7, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        session.setStatus(GymSessionStatus.OPEN);
        session.setCapacity(6);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        when(bookingRepository.existsByUserAndGymSession(user, session))
                .thenReturn(false);
        when(bookingRepository.existsByUserAndGymSession_StartTimeBetween(any(), any(), any()))
                .thenReturn(false);
        when(bookingRepository.countByUserAndGymSession_StartTimeBetweenAndStatus(any(), any(), any(), any()))
                .thenReturn(0L); // under the weekly cap
        when(bookingRepository.countByGymSession(session))
                .thenReturn(6L);

        assertThatThrownBy(()->
                service.bookSession(1L, "user@example.com"))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("Session is full");
    }

    @Test
    void bookSession_succeeds_whenAllChecksPass() {
        ReflectionTestUtils.setField(service, "closeMinutes", 60);

        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 7, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession session = new GymSession();
        session.setStartTime(LocalDateTime.of(2026, 7, 22, 9, 0));
        session.setStatus(GymSessionStatus.OPEN);
        session.setCapacity(6);
        when(gymSessionRepository.findById(1L)).thenReturn(Optional.of(session));

        User user = new User();
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        when(bookingRepository.existsByUserAndGymSession(user, session))
                .thenReturn(false);
        when(bookingRepository.existsByUserAndGymSession_StartTimeBetween(any(), any(), any()))
                .thenReturn(false);
        when(bookingRepository.countByUserAndGymSession_StartTimeBetweenAndStatus(any(), any(), any(), any()))
                .thenReturn(2L); // under the weekly cap
        when(bookingRepository.countByGymSession(session))
                .thenReturn(3L); // under capacity

        Booking savedBooking = new Booking(user, session);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        Booking result = service.bookSession(1L, "user@example.com");

        assertThat(result).isEqualTo(savedBooking);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void cancelMyBooking_throwsException_whenBookingNotFoundOrNotOwned() {
        when(bookingRepository.findByIdAndUser_Email(1L, "user@example.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(()->
                service.cancelMyBooking(1L, "user@example.com"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found or not owned");
    }

    @Test
    void cancelMyBooking_deletesBooking_whenFoundAndOwned() {
        Booking booking = new Booking();
        when(bookingRepository.findByIdAndUser_Email(1L, "user@example.com"))
                .thenReturn(Optional.of(booking));

        service.cancelMyBooking(1L, "user@example.com");

        verify(bookingRepository, times(1)).delete(booking);
    }

    @Test
    void getUserBookings_returnsPageFromRepository() {
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        Page<Booking> expectedPage = new PageImpl<>(List.of(new Booking()));
        Pageable pageable = PageRequest.of(0, 10);
        when(bookingRepository.findByUser(user, pageable)).thenReturn(expectedPage);

        Page<Booking> result = service.getUserBookings("user@example.com", pageable);

        assertThat(result).isEqualTo(expectedPage);
    }

    @Test
    void getAllBookings_returnsPageFromRepository() {
        Page<Booking> expectedPage = new PageImpl<>(List.of(new Booking(), new Booking()));
        Pageable pageable = PageRequest.of(0, 10);
        when(bookingRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<Booking> result = service.getAllBookings(pageable);

        assertThat(result).isEqualTo(expectedPage);
    }

    @Test
    void getActiveBookings_throwsException_whenUserNotFound() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 10);

        assertThatThrownBy(()->
                service.getActiveBookings("user@example.com", pageable))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void getActiveBookings_returnsPageFromRepository_whenUserFound() {
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 7, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        Page<Booking> expectedPage = new PageImpl<>(List.of(new Booking()));
        Pageable pageable = PageRequest.of(0, 10);
        when(bookingRepository.findByUserAndGymSession_StartTimeAfterAndGymSession_Status(
                eq(user), any(LocalDateTime.class), eq(GymSessionStatus.OPEN), eq(pageable)
        )).thenReturn(expectedPage);

        Page<Booking> result = service.getActiveBookings("user@example.com", pageable);

        assertThat(result).isEqualTo(expectedPage);
    }
}
