package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.dto.BookingResponse;
import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.service.BookingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PreAuthorize("hasRole('MEMBER')")
    @PostMapping("/{sessionId}")
    public BookingResponse bookSession(
            @PathVariable Long sessionId,
            Authentication authentication
    ) {
        Booking booking = bookingService.bookSession(sessionId, authentication.getName());
        return mapToResponse(booking);
    }

    @PreAuthorize("hasRole('MEMBER')")
    @GetMapping
    public Page<BookingResponse> myBookings(Authentication authentication, Pageable pageable) {
        return bookingService.getUserBookings(authentication.getName(), pageable)
                .map(this::mapToResponse);
    }

    @PreAuthorize("hasRole('MEMBER')")
    @DeleteMapping("/{bookingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelMyBooking(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {
        bookingService.cancelMyBooking(bookingId, authentication.getName());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public Page<BookingResponse> allBookings(Pageable pageable) {

        return bookingService.getAllBookings(pageable)
                .map(this::mapToResponse);
    }

    @PreAuthorize("hasRole('MEMBER')")
    @GetMapping("/active")
    public Page<BookingResponse> activeBookings(
            Authentication auth,
            Pageable pageable
    ) {
        return bookingService
                .getActiveBookings(auth.getName(), pageable)
                .map(this::mapToResponse);
    }

    @PreAuthorize("hasRole('MEMBER')")
    @GetMapping("/history")
    public Page<BookingResponse> bookingHistory(
            Authentication auth,
            Pageable pageable
    ) {
        return bookingService
                .getBookingHistory(auth.getName(), pageable)
                .map(this::mapToResponse);
    }


    private BookingResponse mapToResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getGymSession().getId(),
                booking.getGymSession().getStartTime(),
                booking.getGymSession().getEndTime(),
                booking.getUser().getEmail(),
                booking.getUser().getName(),
                booking.getUser().getLastName()
        );
    }
}
