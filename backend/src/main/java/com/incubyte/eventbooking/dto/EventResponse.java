
package com.incubyte.eventbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.incubyte.eventbooking.entity.Event;

public class EventResponse {

    private Long id;
    private String name;
    private String eventCode;
    private String description;
    private String venue;
    private LocalDateTime eventDateTime;
    private BigDecimal ticketPrice;
    private int totalSeats;
    private int availableSeats;
    private String status;

    public EventResponse(Event event) {
        this.id = event.getId();
        this.name = event.getName();
        this.eventCode = event.getEventCode();
        this.description = event.getDescription();
        this.venue = event.getVenue();
        this.eventDateTime = event.getEventDateTime();
        this.ticketPrice = event.getTicketPrice();
        this.totalSeats = event.getTotalSeats();
        this.availableSeats = event.getAvailableSeats();
        this.status = event.getStatus().name();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEventCode() {
        return eventCode;
    }

    public String getDescription() {
        return description;
    }

    public String getVenue() {
        return venue;
    }

    public LocalDateTime getEventDateTime() {
        return eventDateTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public String getStatus() {
        return status;
    }
}
