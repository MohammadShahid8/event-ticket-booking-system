
package com.incubyte.eventbooking.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import com.incubyte.eventbooking.enums.EventStatus;


class EventTest {

    @Test
    void shouldReduceAvailableSeatsWhenTicketsAreBooked() {

        // Arrange
        Event event = new Event();
        event.setAvailableSeats(10);

        // Act
        event.bookSeats(3);

        // Assert
        assertEquals(7, event.getAvailableSeats());
    }

    @Test
    void shouldThrowExceptionWhenBookingMoreSeatsThanAvailable() {

        // Arrange
        Event event = new Event();
        event.setAvailableSeats(10);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> event.bookSeats(11)
        );
    }


    @Test
    void shouldThrowExceptionWhenBookingZeroTickets() {

        // Arrange
        Event event = new Event();
        event.setAvailableSeats(10);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> event.bookSeats(0)
        );
    }

    
    @Test
    void shouldThrowExceptionWhenBookingNegativeTickets() {

        // Arrange
        Event event = new Event();
        event.setAvailableSeats(10);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> event.bookSeats(-2)
        );
    }

  @Test
void shouldNotReduceSeatsWhenBookingFails() {
    Event event = new Event();
    event.setAvailableSeats(5);

    assertThrows(
            IllegalArgumentException.class,
            () -> event.bookSeats(6)
    );

    assertEquals(5, event.getAvailableSeats());
}

@Test
void shouldStoreTotalSeatsAndAvailableSeats() {
    Event event = new Event(
            "Java Conference",
            "JAVA-104",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.now().plusDays(10),
            new java.math.BigDecimal("500.00"),
            100
    );

    assertEquals(100, event.getTotalSeats());
    assertEquals(100, event.getAvailableSeats());
}

@Test
void shouldAllowBookingAllAvailableSeats() {
    Event event = new Event();
    event.setAvailableSeats(5);

    event.bookSeats(5);

    assertEquals(0, event.getAvailableSeats());
}


@Test
void shouldInitializeAvailableSeatsEqualToTotalSeats() {
    Event event = new Event(
            "Java Conference",
            "JAVA2026",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.of(2026, 12, 20, 10, 0),
            new java.math.BigDecimal("999.00"),
            100
    );

    assertEquals(100, event.getTotalSeats());
    assertEquals(100, event.getAvailableSeats());
}


@Test
void shouldRejectZeroTicketPrice() {
    Event event = new Event(
            "Java Conference",
            "JAVA2027",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.of(2027, 12, 20, 10, 0),
            BigDecimal.ZERO,
            100
    );

    try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
        Validator validator = factory.getValidator();

        assertEquals(
                1,
                validator.validate(event).size()
        );
    }
}

@Test
void shouldRejectZeroTotalSeats() {
    Event event = new Event(
            "Java Conference",
            "JAVA2028",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.of(2028, 12, 20, 10, 0),
            new BigDecimal("999.00"),
            0
    );

    try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
        Validator validator = factory.getValidator();

        assertEquals(1, validator.validate(event).size());
    }
}


@Test
void shouldRejectPastEventDate() {
    Event event = new Event(
            "Java Conference",
            "JAVA2029",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.of(2020, 1, 1, 10, 0),
            new BigDecimal("999.00"),
            100
    );

    try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
        Validator validator = factory.getValidator();

        assertEquals(1, validator.validate(event).size());
    }
}

@Test
void shouldHaveUpcomingStatusByDefault() {
    Event event = new Event();

    assertEquals(EventStatus.UPCOMING, event.getStatus());
}

@Test
void shouldIncreaseTotalAndAvailableSeatsWhenAdditionalSeatsAreAdded() {
    Event event = new Event(
            "Java Conference",
            "JAVA-101",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.now().plusDays(10),
            new java.math.BigDecimal("500.00"),
            10
    );

    event.bookSeats(3);

    event.addSeats(5);

    assertEquals(15, event.getTotalSeats());
    assertEquals(12, event.getAvailableSeats());
}

@Test
void shouldThrowExceptionWhenAddingZeroSeats() {
    Event event = new Event(
            "Java Conference",
            "JAVA-102",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.now().plusDays(10),
            new java.math.BigDecimal("500.00"),
            10
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> event.addSeats(0)
    );

    assertEquals(10, event.getTotalSeats());
    assertEquals(10, event.getAvailableSeats());
}


@Test
void shouldThrowExceptionWhenAddingNegativeSeats() {
    Event event = new Event(
            "Java Conference",
            "JAVA-103",
            "Java Developer Conference",
            "Delhi",
            java.time.LocalDateTime.now().plusDays(10),
            new java.math.BigDecimal("500.00"),
            10
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> event.addSeats(-5)
    );

    assertEquals(10, event.getTotalSeats());
    assertEquals(10, event.getAvailableSeats());
}



}
