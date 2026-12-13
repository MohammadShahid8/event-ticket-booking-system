
package com.incubyte.eventbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.incubyte.eventbooking.dto.AuthResponse;
import com.incubyte.eventbooking.dto.LoginRequest;
import com.incubyte.eventbooking.dto.RegisterRequest;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.repository.UserRepository;
import com.incubyte.eventbooking.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterNewUserSuccessfully() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Shahid");
        request.setEmail("shahid@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("shahid@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(User.class)))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("Shahid", response.getName());
        assertEquals("shahid@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("test-jwt-token", response.getToken());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldNotRegisterUserWithExistingEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Shahid");
        request.setEmail("shahid@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("shahid@example.com"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authService.register(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldLoginUserWithCorrectCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("shahid@example.com");
        request.setPassword("password123");

        User user = new User(
                "Shahid",
                "shahid@example.com",
                "encodedPassword"
        );

        when(userRepository.findByEmail("shahid@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(true);
        when(jwtService.generateToken(user))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("Shahid", response.getName());
        assertEquals("shahid@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("test-jwt-token", response.getToken());
    }

    @Test
    void shouldNotLoginWithIncorrectPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("shahid@example.com");
        request.setPassword("wrongpassword");

        User user = new User(
                "Shahid",
                "shahid@example.com",
                "encodedPassword"
        );

        when(userRepository.findByEmail("shahid@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(request));
    }

    @Test
    void shouldNotLoginWithUnregisteredEmail() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(request));
    }
}
