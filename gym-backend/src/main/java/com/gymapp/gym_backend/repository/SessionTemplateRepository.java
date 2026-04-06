package com.gymapp.gym_backend.repository;

import com.gymapp.gym_backend.entity.SessionTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface SessionTemplateRepository extends JpaRepository<SessionTemplate, Long> {

    List<SessionTemplate> findByDayOfWeek(DayOfWeek dayOfWeek);
    boolean existsByDayOfWeekAndStartHourAndEndHour(DayOfWeek dayOfWeek, int startHour, int endHour);
}
