package com.gymapp.gym_backend.service;

import com.gymapp.gym_backend.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookingService {
    Booking bookSession(Long sessionId, String userEmail);
    Page<Booking> getUserBookings(String userEmail, Pageable pageable);
    void cancelMyBooking(Long bookingId, String userEmail);
    Page<Booking> getAllBookings(Pageable pageable);
    Page<Booking> getActiveBookings(String email, Pageable pageable);
    Page<Booking> getBookingHistory(String email, Pageable pageable);
}
