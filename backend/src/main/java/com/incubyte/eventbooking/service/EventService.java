
package com.incubyte.eventbooking.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.incubyte.eventbooking.dto.EventRequest;
import com.incubyte.eventbooking.dto.EventResponse;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.enums.EventStatus;
import com.incubyte.eventbooking.repository.EventRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request) {

        if (eventRepository.existsByEventCode(request.getEventCode())) {
            throw new IllegalArgumentException("Event code already exists");
        }

        Event event = new Event(
                request.getName(),
                request.getEventCode(),
                request.getDescription(),
                request.getVenue(),
                request.getEventDateTime(),
                request.getTicketPrice(),
                request.getTotalSeats()
        );

        Event savedEvent = eventRepository.save(event);

        return new EventResponse(savedEvent);
    }

    @Transactional
    public EventResponse updateEvent(Long eventId, EventRequest request) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (!event.getEventCode().equals(request.getEventCode())
                && eventRepository.existsByEventCode(request.getEventCode())) {
            throw new IllegalArgumentException("Event code already exists");
        }

        event.setName(request.getName());
        event.setEventCode(request.getEventCode());
        event.setDescription(request.getDescription());
        event.setVenue(request.getVenue());
        event.setEventDateTime(request.getEventDateTime());
        event.setTicketPrice(request.getTicketPrice());

        event.updateTotalSeats(request.getTotalSeats());
        return new EventResponse(eventRepository.save(event));
    }

@Transactional
public EventResponse addSeats(Long eventId, int seats) {

    Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found"));

    event.addSeats(seats);

    return new EventResponse(eventRepository.save(event));
}


    public void deleteEvent(Long eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        eventRepository.delete(event);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getUpcomingEvents() {

        return eventRepository
                .findByStatusAndEventDateTimeAfterOrderByEventDateTimeAsc(
                        EventStatus.UPCOMING,
                        LocalDateTime.now()
                )
                .stream()
                .map(EventResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> searchEvents(String name) {

        return eventRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(EventResponse::new)
                .toList();
    }
}
