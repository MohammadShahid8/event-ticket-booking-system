
package com.incubyte.eventbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.incubyte.eventbooking.dto.EventRequest;
import com.incubyte.eventbooking.dto.EventResponse;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.enums.EventStatus;
import com.incubyte.eventbooking.repository.EventRepository;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private EventRequest createRequest() {
        EventRequest request = new EventRequest();
        request.setName("Java Conference");
        request.setEventCode("JAVA101");
        request.setDescription("Java technology conference");
        request.setVenue("Delhi");
        request.setEventDateTime(LocalDateTime.now().plusDays(10));
        request.setTicketPrice(new BigDecimal("500.00"));
        request.setTotalSeats(100);
        return request;
    }

    private Event createEvent() {
        return new Event(
                "Java Conference",
                "JAVA101",
                "Java technology conference",
                "Delhi",
                LocalDateTime.now().plusDays(10),
                new BigDecimal("500.00"),
                100
        );
    }

    @Test
    void shouldCreateEventSuccessfully() {
        EventRequest request = createRequest();

        when(eventRepository.existsByEventCode("JAVA101"))
                .thenReturn(false);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse response = eventService.createEvent(request);

        assertEquals("Java Conference", response.getName());
        assertEquals("JAVA101", response.getEventCode());
        assertEquals(100, response.getTotalSeats());
        assertEquals(100, response.getAvailableSeats());

        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldNotCreateEventWithDuplicateCode() {
        EventRequest request = createRequest();

        when(eventRepository.existsByEventCode("JAVA101"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(request));
    }

    @Test
    void shouldUpdateEventSuccessfully() {
        Event event = createEvent();
        event.bookSeats(20);

        EventRequest request = createRequest();
        request.setName("Updated Java Conference");
        request.setTotalSeats(120);

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse response = eventService.updateEvent(1L, request);

        assertEquals("Updated Java Conference", response.getName());
        assertEquals(120, response.getTotalSeats());
        assertEquals(100, response.getAvailableSeats());
    }

    @Test
    void shouldDeleteEventSuccessfully() {
        Event event = createEvent();

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        eventService.deleteEvent(1L);

        verify(eventRepository).delete(event);
    }

  @Test
void shouldReturnUpcomingEvents() {
    Event event = createEvent();

    when(eventRepository
            .findByStatusAndEventDateTimeAfterOrderByEventDateTimeAsc(
                    org.mockito.ArgumentMatchers.eq(EventStatus.UPCOMING),
                    any(LocalDateTime.class)))
            .thenReturn(List.of(event));

    List<EventResponse> responses = eventService.getUpcomingEvents();

    assertEquals(1, responses.size());
    assertEquals("Java Conference", responses.get(0).getName());
}

    @Test
    void shouldSearchEventsByName() {
        Event event = createEvent();

        when(eventRepository.findByNameContainingIgnoreCase("Java"))
                .thenReturn(List.of(event));

        List<EventResponse> responses = eventService.searchEvents("Java");

        assertEquals(1, responses.size());
        assertEquals("JAVA101", responses.get(0).getEventCode());
    }
}
