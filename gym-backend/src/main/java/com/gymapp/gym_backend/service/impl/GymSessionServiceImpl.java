package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.BookingRepository;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import com.gymapp.gym_backend.service.GymSessionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GymSessionServiceImpl implements GymSessionService {

    private final GymSessionRepository gymSessionRepository;
    private final BookingRepository bookingRepository;

    public GymSessionServiceImpl(GymSessionRepository gymSessionRepository, BookingRepository bookingRepository) {
        this.gymSessionRepository = gymSessionRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public GymSession createSession(LocalDateTime start, LocalDateTime end, int capacity) {

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        boolean overlaps = gymSessionRepository
                .existsByStartTimeLessThanAndEndTimeGreaterThan(end, start);

        if (overlaps) {
            throw new IllegalArgumentException("Session overlaps with an existing session");
        }

        GymSession session = new GymSession(start, end, capacity);
        return gymSessionRepository.save(session);
    }

    @Override
    public Page<GymSession> getAllSessions(
            @PageableDefault(size = 45, sort = "start")
            Pageable pageable) {
        return gymSessionRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public void closeSession(Long sessionId) {
        GymSession session = gymSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        List<Booking> activeBookings = bookingRepository.findByGymSessionAndStatus(
                session,
                BookingStatus.ACTIVE
        );
        bookingRepository.deleteAll(activeBookings);
        session.setStatus(GymSessionStatus.CLOSED);
        gymSessionRepository.save(session);
    }

    @Override
    @Transactional
    public void openSession(Long sessionId) {
        GymSession session = gymSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        session.setStatus(GymSessionStatus.OPEN);
    }
}
