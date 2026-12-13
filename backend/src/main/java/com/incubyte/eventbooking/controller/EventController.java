
package com.incubyte.eventbooking.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.incubyte.eventbooking.dto.AddSeatsRequest;
import com.incubyte.eventbooking.dto.EventRequest;
import com.incubyte.eventbooking.dto.EventResponse;
import com.incubyte.eventbooking.service.EventService;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(request));
    }

    @PutMapping("/{eventId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.ok(
                eventService.updateEvent(eventId, request));
    }

    @DeleteMapping("/{eventId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable Long eventId) {

        eventService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<EventResponse>> getUpcomingEvents() {

        return ResponseEntity.ok(eventService.getUpcomingEvents());
    }

    @GetMapping("/search")
    public ResponseEntity<List<EventResponse>> searchEvents(
            @RequestParam String name) {

        return ResponseEntity.ok(eventService.searchEvents(name));
    }

    @PostMapping("/{eventId}/seats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventResponse> addSeats(
            @PathVariable Long eventId,
            @Valid @RequestBody AddSeatsRequest request) {

        return ResponseEntity.ok(
                eventService.addSeats(eventId, request.getSeats()));
    }
}
