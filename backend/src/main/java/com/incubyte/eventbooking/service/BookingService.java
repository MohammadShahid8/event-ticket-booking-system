
package com.incubyte.eventbooking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.incubyte.eventbooking.entity.Booking;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.enums.EventStatus;
import com.incubyte.eventbooking.repository.BookingRepository;
import com.incubyte.eventbooking.repository.EventRepository;
import com.incubyte.eventbooking.repository.UserRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Booking bookTickets(String userEmail, Long eventId, int ticketCount) {

        if (ticketCount < 1) {
            throw new IllegalArgumentException(
                    "Ticket count must be greater than zero");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found"));

        if (event.getStatus() != EventStatus.UPCOMING) {
            throw new IllegalArgumentException(
                    "Event is not available for booking");
        }

        if (!event.getEventDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Cannot book a past event");
        }

        event.bookSeats(ticketCount);

        BigDecimal totalPrice = event.getTicketPrice()
                .multiply(BigDecimal.valueOf(ticketCount));

        Booking booking = new Booking(
                user,
                event,
                ticketCount,
                totalPrice
        );

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String userEmail) {
        return bookingRepository
                .findByUserEmailOrderByBookingDateTimeDesc(userEmail);
    }

    @Transactional
    public Booking cancelBooking(Long bookingId, String userEmail) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new IllegalArgumentException(
                    "You can only cancel your own booking");
        }

        if (booking.getStatus().name().equals("CANCELLED")) {
            throw new IllegalArgumentException(
                    "Booking is already cancelled");
        }

        Event event = booking.getEvent();

        if (!event.getEventDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Cannot cancel booking after event has started");
        }

        event.releaseSeats(booking.getTicketCount());
        booking.cancel();

        return bookingRepository.save(booking);
    }
}
