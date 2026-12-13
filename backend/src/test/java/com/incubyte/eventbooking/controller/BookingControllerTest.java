
package com.incubyte.eventbooking.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incubyte.eventbooking.config.SecurityConfig;
import com.incubyte.eventbooking.entity.Booking;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.repository.UserRepository;
import com.incubyte.eventbooking.security.JwtAuthenticationFilter;
import com.incubyte.eventbooking.security.JwtService;
import com.incubyte.eventbooking.service.BookingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookingController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtService jwtService;

    private Booking createBooking() {

        User user = new User(
                "Test User",
                "test@example.com",
                "password123"
        );

        Event event = new Event(
                "Java Conference",
                "JAVA101",
                "Java development event",
                "Delhi",
                LocalDateTime.now().plusDays(10),
                new BigDecimal("500.00"),
                100
        );

        return new Booking(
                user,
                event,
                2,
                new BigDecimal("1000.00")
        );
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldBookTicketsSuccessfully() throws Exception {

        Booking booking = createBooking();

        when(bookingService.bookTickets(
                "test@example.com",
                1L,
                2
        )).thenReturn(booking);

        String request = """
                {
                    "eventId": 1,
                    "ticketCount": 2
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventName")
                        .value("Java Conference"))
                .andExpect(jsonPath("$.ticketCount").value(2))
                .andExpect(jsonPath("$.totalPrice").value(1000.00))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(bookingService).bookTickets(
                "test@example.com",
                1L,
                2
        );
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldRejectBookingWithInvalidTicketCount() throws Exception {

        String request = """
                {
                    "eventId": 1,
                    "ticketCount": 0
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldReturnMyBookings() throws Exception {

        Booking booking = createBooking();

        when(bookingService.getUserBookings("test@example.com"))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/bookings/my-bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventName")
                        .value("Java Conference"))
                .andExpect(jsonPath("$[0].ticketCount").value(2))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));

        verify(bookingService).getUserBookings("test@example.com");
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldCancelBookingSuccessfully() throws Exception {

        Booking booking = createBooking();
        booking.cancel();

        when(bookingService.cancelBooking(1L, "test@example.com"))
                .thenReturn(booking);

        mockMvc.perform(put("/api/bookings/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(bookingService).cancelBooking(1L, "test@example.com");
    }
}
