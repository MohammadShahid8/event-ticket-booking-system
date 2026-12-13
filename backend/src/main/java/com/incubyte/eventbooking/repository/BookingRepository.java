
package com.incubyte.eventbooking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incubyte.eventbooking.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserEmailOrderByBookingDateTimeDesc(String email);
}
