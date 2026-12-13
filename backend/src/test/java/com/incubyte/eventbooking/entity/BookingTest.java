package com.incubyte.eventbooking.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.incubyte.eventbooking.enums.BookingStatus;

public class BookingTest {

@Test
void shouldCreateBookingWithCorrectDetails() {

    User user = new User(
            "Rahul",
            "rahul@gmail.com",
            "hashedPassword"
    );

    Event event = new Event(
            "Java Conference",
            "JAVA101",
            "Java Technology Event",
            "Delhi",
            java.time.LocalDateTime.now().plusDays(10),
            new BigDecimal("500.00"),
            100
    );

    Booking booking = new Booking(
            user,
            event,
            2,
            new BigDecimal("1000.00")
    );

    assertEquals(user, booking.getUser());
    assertEquals(event, booking.getEvent());
    assertEquals(2, booking.getTicketCount());
    assertEquals(new BigDecimal("1000.00"), booking.getTotalPrice());
    assertNotNull(booking.getBookingDateTime());
    assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
}
@Test
void shouldCreateBookingWithDefaultConstructor() {

    Booking booking = new Booking();

    assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
}
@Test
void shouldChangeBookingStatusToCancelled() {

    Booking booking = new Booking();

    booking.cancel();

    assertEquals(BookingStatus.CANCELLED, booking.getStatus());
}




}