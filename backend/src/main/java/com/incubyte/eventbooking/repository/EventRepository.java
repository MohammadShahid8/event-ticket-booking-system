
package com.incubyte.eventbooking.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.enums.EventStatus;

public interface EventRepository extends JpaRepository<Event, Long> {

    // Find upcoming events
    List<Event> findByStatusAndEventDateTimeAfterOrderByEventDateTimeAsc(
            EventStatus status,
            LocalDateTime currentDateTime
    );

    // Search events by name
    List<Event> findByNameContainingIgnoreCase(String name);

    boolean existsByEventCode(String eventCode);
}
