package com.incubyte.eventbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.incubyte.eventbooking.enums.BookingStatus;

@Entity
@Table(name = "bookings")
public class Booking {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "event_id", nullable = false)
private Event event;

@Column(nullable = false)
private int ticketCount;

@Column(nullable = false, precision = 10, scale = 2)
private java.math.BigDecimal totalPrice;

@Column(nullable = false)
private java.time.LocalDateTime bookingDateTime;

@Enumerated(EnumType.STRING)
@Column(nullable = false)
private BookingStatus status = BookingStatus.CONFIRMED;

public Booking() {
}

public Booking(User user, Event event, int ticketCount, java.math.BigDecimal totalPrice) {
    this.user = user;
    this.event = event;
    this.ticketCount = ticketCount;
    this.totalPrice = totalPrice;
    this.bookingDateTime = java.time.LocalDateTime.now();
}

public Long getId() {
    return id;
}

public User getUser() {
    return user;
}
public Event getEvent() {
    return event;
}

public int getTicketCount() {
    return ticketCount;
}

public java.math.BigDecimal getTotalPrice() {
    return totalPrice;
}

public java.time.LocalDateTime getBookingDateTime() {
    return bookingDateTime;
}

public BookingStatus getStatus() {
    return status;
}

public void cancel() {
    this.status = BookingStatus.CANCELLED;
}


}