package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.*;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.exceptions.BusinessConflictException;
import com.gymapp.gym_backend.repository.*;
import com.gymapp.gym_backend.service.BookingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;


@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final GymSessionRepository gymSessionRepository;
    private final UserRepository userRepository;

    private final Clock clock;

    @Value("${gym.booking.close-minutes}")
    private int closeMinutes;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            GymSessionRepository gymSessionRepository,
            UserRepository userRepository,
            Clock clock
    ) {
        this.bookingRepository = bookingRepository;
        this.gymSessionRepository = gymSessionRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Booking bookSession(Long sessionId, String userEmail) {

        GymSession session = gymSessionRepository.findById(sessionId)
                .orElseThrow(() -> new BusinessConflictException("Session not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BusinessConflictException("User not found"));

        if (session.getStartTime().isBefore(LocalDateTime.now(clock))) {
            throw new BusinessConflictException("Session has already started or finished");
        }

        if (session.getStatus() != GymSessionStatus.OPEN) {
            throw new BusinessConflictException("Session is not open for booking");
        }

        LocalDateTime closingTime = session.getStartTime().minusMinutes(closeMinutes);
        if (LocalDateTime.now(clock).isAfter(closingTime)) {
            throw new BusinessConflictException("Bookings close " + closeMinutes + " minutes before session start");
        }

        if (bookingRepository.existsByUserAndGymSession(user, session)) {
            throw new BusinessConflictException("User already booked this session");
        }

        LocalDate sessionDate = session.getStartTime().toLocalDate();
        LocalDateTime startOfDay = sessionDate.atStartOfDay();
        LocalDateTime endOfDay = sessionDate.atTime(23, 59, 59);

        if (bookingRepository
                .existsByUserAndGymSession_StartTimeBetween(
                        user,
                        startOfDay,
                        endOfDay
                )) {
            throw new BusinessConflictException("You already have a booking for this day");
        }

        // ISO week: Monday → Sunday
        LocalDate weekStartDate =
                sessionDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEndDate =
                sessionDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        LocalDateTime weekStart = weekStartDate.atStartOfDay();
        LocalDateTime weekEnd = weekEndDate.atTime(23, 59, 59);

        long weeklyBookings = bookingRepository
                .countByUserAndGymSession_StartTimeBetweenAndStatus(
                        user,
                        weekStart,
                        weekEnd,
                        BookingStatus.ACTIVE
                );

        if (weeklyBookings >= 3) {
            throw new BusinessConflictException("You can only book up to 3 sessions per week");
        }

        long bookedCount = bookingRepository.countByGymSession(session);

        if (bookedCount >= session.getCapacity()) {
            throw new BusinessConflictException("Session is full");
        }

        Booking booking = new Booking(user, session);
        return bookingRepository.save(booking);
    }

    @Override
    public Page<Booking> getUserBookings(String userEmail, Pageable pageable) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return bookingRepository.findByUser(user, pageable);
    }

    @Override
    public Page<Booking> getAllBookings(Pageable pageable) {

        return bookingRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public void cancelMyBooking(Long bookingId, String userEmail) {

        Booking booking = bookingRepository.findByIdAndUser_Email(bookingId, userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found or not owned by user"));

        bookingRepository.delete(booking);
    }

    @Override
    public Page<Booking> getActiveBookings(String email, Pageable pageable) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return bookingRepository.findByUserAndGymSession_StartTimeAfterAndGymSession_Status(
                user,
                LocalDateTime.now(clock),
                GymSessionStatus.OPEN,
                pageable
        );
    }

    public Page<Booking> getBookingHistory(String email, Pageable pageable) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return bookingRepository.findByUserAndGymSession_Status(user, GymSessionStatus.COMPLETED, pageable);
    }
}
