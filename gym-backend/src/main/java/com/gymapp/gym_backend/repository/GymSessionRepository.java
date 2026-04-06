package com.gymapp.gym_backend.repository;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface GymSessionRepository extends JpaRepository<GymSession, Long> {

    List<GymSession> findByStatusAndStartTimeBefore(
            GymSessionStatus status,
            LocalDateTime time
    );

    boolean existsByStartTimeLessThanAndEndTimeGreaterThan(
            LocalDateTime end,
            LocalDateTime start
    );

    Optional<GymSession> findByStartTimeAndEndTime(
            LocalDateTime start,
            LocalDateTime end
    );
}
