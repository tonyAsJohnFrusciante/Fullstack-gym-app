package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.controller.dto.CreateSessionRequest;
import com.gymapp.gym_backend.controller.dto.GymSessionResponse;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.repository.BookingRepository;
import com.gymapp.gym_backend.repository.BookingStatusCount;
import com.gymapp.gym_backend.service.GymSessionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sessions")
public class GymSessionController {

    private final GymSessionService gymSessionService;
    private final BookingRepository bookingRepository;

    public GymSessionController(GymSessionService gymSessionService,
                                BookingRepository bookingRepository
                                ) {
        this.gymSessionService = gymSessionService;
        this.bookingRepository = bookingRepository;
    }

    //ADMIN: create session
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public GymSession create(@Valid @RequestBody CreateSessionRequest request) {

        return gymSessionService.createSession(
                request.startTime(),
                request.endTime(),
                request.capacity()
        );
    }

    //ADMIN & MEMBER: view sessions
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    @GetMapping
    public Page<GymSessionResponse> getAllSessions(Pageable pageable) {

        Page<GymSession> sessions = gymSessionService.getAllSessions(pageable);

        List<Long> sessionIds = sessions.getContent().stream()
                .map(GymSession::getId)
                .toList();

        Map<Long, Long> bookedCounts = sessionIds.isEmpty()
                ? Map.of()
                : bookingRepository.countByGymSessionIdInAndStatus(sessionIds, BookingStatus.ACTIVE)
                    .stream()
                    .collect(Collectors.toMap(
                            BookingStatusCount::getGymSessionId,
                            BookingStatusCount::getCount
                    ));

        return sessions.map(session -> {
            int bookedCount = bookedCounts.getOrDefault(session.getId(), 0L).intValue();
            return new GymSessionResponse(
                    session.getId(),
                    session.getStartTime(),
                    session.getEndTime(),
                    session.getCapacity(),
                    bookedCount,
                    session.getCapacity() - bookedCount,
                    session.getStatus()
            );
        });
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/close")
    public void closeSession(@PathVariable Long id) {
        gymSessionService.closeSession(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/open")
    public void openSession(@PathVariable Long id) {
        gymSessionService.openSession(id);
    }
}
