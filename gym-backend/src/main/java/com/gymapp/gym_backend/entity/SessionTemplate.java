package com.gymapp.gym_backend.entity;

import jakarta.persistence.*;

import java.time.DayOfWeek;

@Entity
@Table(name = "session_templates")
public class SessionTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private int startHour;

    @Column(nullable = false)
    private int endHour;

    public SessionTemplate() {
    }

    public SessionTemplate(DayOfWeek dayOfWeek, int startHour, int endHour) {
        this.dayOfWeek = dayOfWeek;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public int getStartHour() {
        return startHour;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public Long getId() {
        return id;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public void setStartHour(int startHour) {
        this.startHour = startHour;
    }

    public void setEndHour(int endHour) {
        this.endHour = endHour;
    }
}
