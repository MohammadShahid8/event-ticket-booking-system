
package com.incubyte.eventbooking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BookingRequest {

    @NotNull(message = "Event ID is required")
    @Positive(message = "Event ID must be greater than zero")
    private Long eventId;

    @NotNull(message = "Ticket count is required")
    @Positive(message = "Ticket count must be greater than zero")
    private Integer ticketCount;

    public BookingRequest() {
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Integer getTicketCount() {
        return ticketCount;
    }

    public void setTicketCount(Integer ticketCount) {
        this.ticketCount = ticketCount;
    }
}
