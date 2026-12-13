
package com.incubyte.eventbooking.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Future;
import com.incubyte.eventbooking.enums.EventStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "events")

public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String eventCode;
    private String description;
    private String venue;
    @NotNull(message = "Event date and time is required")
    @Future(message = "Event date and time must be in the future")
    @Column(nullable = false)
    private java.time.LocalDateTime eventDateTime;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status = EventStatus.UPCOMING;
    @NotNull(message = "Ticket price is required")
    @DecimalMin(value = "0.01", message = "Ticket price must be greater than zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal ticketPrice;
    @Positive(message = "Total seats must be greater than zero")
    @Column(nullable = false)
    private int totalSeats;
    @Min(value = 0, message = "Available seats cannot be negative")
    @Column(nullable = false)
    private int availableSeats;

    public int getAvailableSeats() {
        return availableSeats;
    }

    public Event(
        String name,
        String eventCode,
        String description,
        String venue,
        java.time.LocalDateTime eventDateTime,
        java.math.BigDecimal ticketPrice,
        int totalSeats
) {
    this.name = name;
    this.eventCode = eventCode;
    this.description = description;
    this.venue = venue;
    this.eventDateTime = eventDateTime;
    this.ticketPrice = ticketPrice;
    this.totalSeats = totalSeats;
    this.availableSeats = totalSeats;
}

    
public String getName() {
    return name;
}

public void setName(String name) {
    this.name = name;
}

public String getEventCode() {
    return eventCode;
}

public void setEventCode(String eventCode) {
    this.eventCode = eventCode;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public String getVenue() {
    return venue;
}

public void setVenue(String venue) {
    this.venue = venue;
}

public java.time.LocalDateTime getEventDateTime() {
    return eventDateTime;
}

public void setEventDateTime(java.time.LocalDateTime eventDateTime) {
    this.eventDateTime = eventDateTime;
}

public java.math.BigDecimal getTicketPrice() {
    return ticketPrice;
}

public void setTicketPrice(java.math.BigDecimal ticketPrice) {
    this.ticketPrice = ticketPrice;
}

public int getTotalSeats() {
    return totalSeats;
}


public void setAvailableSeats(int availableSeats) {
    this.availableSeats = availableSeats;
}


public EventStatus getStatus() {
    return status;
}

public void setStatus(EventStatus status) {
    this.status = status;
}

public void addSeats(int additionalSeats) {

    if (additionalSeats < 1) {
        throw new IllegalArgumentException(
                "Additional seats must be at least 1"
        );
    }

    this.totalSeats += additionalSeats;
    this.availableSeats += additionalSeats;
}


public void updateTotalSeats(int newTotalSeats) {
    if (newTotalSeats < 1) {
        throw new IllegalArgumentException("Total seats must be greater than zero");
    }

    int bookedSeats = totalSeats - availableSeats;

    if (newTotalSeats < bookedSeats) {
        throw new IllegalArgumentException(
                "Total seats cannot be less than already booked seats");
    }

    totalSeats = newTotalSeats;
    availableSeats = newTotalSeats - bookedSeats;
}


public void bookSeats(int ticketCount) {

    if (ticketCount < 1) {
        throw new IllegalArgumentException(
                "Ticket count must be at least 1"
        );
    }

    if (ticketCount > availableSeats) {
        throw new IllegalArgumentException(
                "Not enough seats available"
        );
    }

    this.availableSeats -= ticketCount;
}

    public Event() {
    }

    public Long getId() {
        return id;
    }

    public void releaseSeats(int seats) {
    if (seats < 1) {
        throw new IllegalArgumentException("Seat count must be greater than zero");
    }

    if (availableSeats + seats > totalSeats) {
        throw new IllegalArgumentException("Cannot release more seats than were booked");
    }

    availableSeats += seats;
}

}
