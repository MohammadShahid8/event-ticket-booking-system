
package com.incubyte.eventbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.incubyte.eventbooking.entity.Booking;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.enums.BookingStatus;
import com.incubyte.eventbooking.enums.EventStatus;
import com.incubyte.eventbooking.repository.BookingRepository;
import com.incubyte.eventbooking.repository.EventRepository;
import com.incubyte.eventbooking.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private Event event;

    @BeforeEach
    void setUp() {

        user = new User(
                "Test User",
                "test@example.com",
                "password123"
        );

        event = new Event(
                "Java Conference",
                "JAVA101",
                "Java technology conference",
                "Delhi",
                LocalDateTime.now().plusDays(10),
                new BigDecimal("500.00"),
                10
        );
    }

    @Test
    void shouldBookTicketsSuccessfully() {

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking booking = bookingService.bookTickets(
                "test@example.com",
                1L,
                2
        );

        assertEquals(2, booking.getTicketCount());
        assertEquals(new BigDecimal("1000.00"), booking.getTotalPrice());
        assertEquals(8, event.getAvailableSeats());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void shouldRejectInvalidTicketCount() {

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.bookTickets(
                        "test@example.com",
                        1L,
                        0
                ));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenUserDoesNotExist() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.bookTickets(
                        "unknown@example.com",
                        1L,
                        2
                ));
    }

    @Test
    void shouldRejectBookingWhenEventDoesNotExist() {

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.bookTickets(
                        "test@example.com",
                        2L,
                        2
                ));
    }

    @Test
    void shouldRejectBookingWhenSeatsAreInsufficient() {

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.bookTickets(
                        "test@example.com",
                        1L,
                        11
                ));

        assertEquals(10, event.getAvailableSeats());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingForPastEvent() {

        event.setEventDateTime(LocalDateTime.now().minusDays(1));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.bookTickets(
                        "test@example.com",
                        1L,
                        2
                ));

        assertEquals(10, event.getAvailableSeats());
    }

    @Test
    void shouldRejectBookingForUnavailableEvent() {

        event.setStatus(EventStatus.CANCELLED);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.bookTickets(
                        "test@example.com",
                        1L,
                        2
                ));

        assertEquals(10, event.getAvailableSeats());
    }

    @Test
    void shouldReturnUserBookings() {

        Booking booking = new Booking(
                user,
                event,
                2,
                new BigDecimal("1000.00")
        );

        when(bookingRepository
                .findByUserEmailOrderByBookingDateTimeDesc("test@example.com"))
                .thenReturn(List.of(booking));

        List<Booking> bookings =
                bookingService.getUserBookings("test@example.com");

        assertEquals(1, bookings.size());
        assertEquals(2, bookings.get(0).getTicketCount());
    }

    @Test
    void shouldCancelBookingAndRestoreSeats() {

        event.bookSeats(2);

        Booking booking = new Booking(
                user,
                event,
                2,
                new BigDecimal("1000.00")
        );

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking cancelledBooking =
                bookingService.cancelBooking(1L, "test@example.com");

        assertEquals(BookingStatus.CANCELLED, cancelledBooking.getStatus());
        assertEquals(10, event.getAvailableSeats());
    }

    @Test
    void shouldRejectCancellationByAnotherUser() {

        event.bookSeats(2);

        Booking booking = new Booking(
                user,
                event,
                2,
                new BigDecimal("1000.00")
        );

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(
                        1L,
                        "another@example.com"
                ));

        assertEquals(8, event.getAvailableSeats());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void shouldRejectCancellationWhenAlreadyCancelled() {

        Booking booking = new Booking(
                user,
                event,
                2,
                new BigDecimal("1000.00")
        );

        booking.cancel();

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(
                        1L,
                        "test@example.com"
                ));
    }

    @Test
    void shouldRejectCancellationAfterEventStarts() {

        event.setEventDateTime(LocalDateTime.now().minusMinutes(1));

        Booking booking = new Booking(
                user,
                event,
                2,
                new BigDecimal("1000.00")
        );

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(
                        1L,
                        "test@example.com"
                ));

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }
}
