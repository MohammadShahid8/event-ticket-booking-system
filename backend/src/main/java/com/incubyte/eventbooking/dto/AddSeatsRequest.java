
package com.incubyte.eventbooking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class AddSeatsRequest {

    @NotNull(message = "Seat count is required")
    @Positive(message = "Seat count must be greater than zero")
    private Integer seats;

    public AddSeatsRequest() {
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
    }
}
