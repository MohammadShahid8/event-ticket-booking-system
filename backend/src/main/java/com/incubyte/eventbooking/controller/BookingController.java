
package com.incubyte.eventbooking.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.incubyte.eventbooking.dto.BookingRequest;
import com.incubyte.eventbooking.dto.BookingResponse;
import com.incubyte.eventbooking.entity.Booking;
import com.incubyte.eventbooking.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> bookTickets(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {

        Booking booking = bookingService.bookTickets(
                authentication.getName(),
                request.getEventId(),
                request.getTicketCount()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BookingResponse(booking));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            Authentication authentication) {

        List<BookingResponse> bookings = bookingService
                .getUserBookings(authentication.getName())
                .stream()
                .map(BookingResponse::new)
                .toList();

        return ResponseEntity.ok(bookings);
    }

    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long bookingId,
            Authentication authentication) {

        Booking booking = bookingService.cancelBooking(
                bookingId,
                authentication.getName()
        );

        return ResponseEntity.ok(new BookingResponse(booking));
    }
}
