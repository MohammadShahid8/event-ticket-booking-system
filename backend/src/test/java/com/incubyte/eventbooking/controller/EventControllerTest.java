
package com.incubyte.eventbooking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.test.context.support.WithMockUser;

import com.incubyte.eventbooking.config.SecurityConfig;
import com.incubyte.eventbooking.dto.EventRequest;
import com.incubyte.eventbooking.dto.EventResponse;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.repository.UserRepository;
import com.incubyte.eventbooking.security.JwtAuthenticationFilter;
import com.incubyte.eventbooking.security.JwtService;
import com.incubyte.eventbooking.service.EventService;

@WebMvcTest(EventController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtService jwtService;

    private EventResponse createEventResponse() {
        Event event = new Event(
                "Java Conference",
                "JAVA101",
                "Java technology conference",
                "Delhi",
                LocalDateTime.of(2099, 5, 10, 10, 0),
                new BigDecimal("500.00"),
                100
        );

        return new EventResponse(event);
    }

    private String eventRequestJson() {
        return """
                {
                    "name": "Java Conference",
                    "eventCode": "JAVA101",
                    "description": "Java technology conference",
                    "venue": "Delhi",
                    "eventDateTime": "2099-05-10T10:00:00",
                    "ticketPrice": 500.00,
                    "totalSeats": 100
                }
                """;
    }

    @Test
    void shouldReturnUpcomingEvents() throws Exception {

        when(eventService.getUpcomingEvents())
                .thenReturn(List.of(createEventResponse()));

        mockMvc.perform(get("/api/events/upcoming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Java Conference"));
    }

    @Test
    void shouldSearchEventsByName() throws Exception {

        when(eventService.searchEvents("Java"))
                .thenReturn(List.of(createEventResponse()));

        mockMvc.perform(get("/api/events/search")
                        .param("name", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventCode").value("JAVA101"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateEventAsAdmin() throws Exception {

        when(eventService.createEvent(any(EventRequest.class)))
                .thenReturn(createEventResponse());

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Java Conference"));
    }

    @Test
    void shouldRejectEventCreationWithoutAuthentication() throws Exception {

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void shouldRejectEventCreationByCustomer() throws Exception {

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateEventAsAdmin() throws Exception {

        when(eventService.updateEvent(eq(1L), any(EventRequest.class)))
                .thenReturn(createEventResponse());

        mockMvc.perform(put("/api/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventCode").value("JAVA101"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteEventAsAdmin() throws Exception {

        mockMvc.perform(delete("/api/events/1"))
                .andExpect(status().isNoContent());

        verify(eventService).deleteEvent(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAddSeatsAsAdmin() throws Exception {

        when(eventService.addSeats(1L, 20))
                .thenReturn(createEventResponse());

        mockMvc.perform(post("/api/events/1/seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "seats": 20
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Java Conference"));
    }
}
