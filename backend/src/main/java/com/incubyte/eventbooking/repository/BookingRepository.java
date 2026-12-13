package com.incubyte.eventbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incubyte.eventbooking.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

}