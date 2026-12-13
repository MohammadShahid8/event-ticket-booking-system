package com.incubyte.eventbooking.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.incubyte.eventbooking.entity.Booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import com.incubyte.eventbooking.repository.BookingRepository;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.entity.Event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class BookingRepositoryTest {

@Autowired
private BookingRepository bookingRepository;
@Autowired
private TestEntityManager entityManager;

@Test
void shouldSaveAndFindBooking() {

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
        LocalDateTime.now().plusDays(10),
        new BigDecimal("500.00"),
        100
);

entityManager.persist(user);
entityManager.persist(event);

Booking booking = new Booking(
        user,
        event,
        2,
        new BigDecimal("1000.00")
);

    Booking savedBooking = bookingRepository.save(booking);

    assertNotNull(savedBooking.getId());

    Booking foundBooking = bookingRepository.findById(savedBooking.getId())
            .orElseThrow();

    assertEquals(savedBooking.getId(), foundBooking.getId());
}

}