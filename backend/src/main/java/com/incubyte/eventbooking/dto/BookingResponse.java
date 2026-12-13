
package com.incubyte.eventbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.incubyte.eventbooking.entity.Booking;

public class BookingResponse {

    private Long id;
    private Long eventId;
    private String eventName;
    private int ticketCount;
    private BigDecimal totalPrice;
    private LocalDateTime bookingDateTime;
    private String status;

    public BookingResponse(Booking booking) {
        this.id = booking.getId();
        this.eventId = booking.getEvent().getId();
        this.eventName = booking.getEvent().getName();
        this.ticketCount = booking.getTicketCount();
        this.totalPrice = booking.getTotalPrice();
        this.bookingDateTime = booking.getBookingDateTime();
        this.status = booking.getStatus().name();
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public int getTicketCount() {
        return ticketCount;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getBookingDateTime() {
        return bookingDateTime;
    }

    public String getStatus() {
        return status;
    }
}
