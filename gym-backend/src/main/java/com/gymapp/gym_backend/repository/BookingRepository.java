package com.gymapp.gym_backend.repository;

import com.gymapp.gym_backend.entity.*;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countByGymSession(GymSession gymSession);

    boolean existsByUserAndGymSession(
            User user,
            GymSession gymSession
    );

    Page<Booking> findByUser(
            User user,
            Pageable pageable
    );

    Optional<Booking> findByIdAndUser_Email(
            Long id,
            String email
    );

    Page<Booking> findByUserAndGymSession_Status(
            User user,
            GymSessionStatus status,
            Pageable pageable
    );

    boolean existsByUserAndGymSession_StartTimeBetween(
            User user,
            LocalDateTime start,
            LocalDateTime end
    );

    Page<Booking> findByUserAndGymSession_StartTimeAfterAndGymSession_Status(
            User user,
            LocalDateTime now,
            GymSessionStatus status,
            Pageable pageable
    );

    long countByGymSessionAndStatus(
            GymSession session,
            BookingStatus status
    );

    long countByUserAndGymSession_StartTimeBetweenAndStatus(
            User user,
            LocalDateTime start,
            LocalDateTime end,
            BookingStatus status
    );

    List<Booking> findByGymSessionAndStatus(
            GymSession gymSession,
            BookingStatus status
    );
}

