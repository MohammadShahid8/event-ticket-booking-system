package com.incubyte.eventbooking.entity;

import org.junit.jupiter.api.Test;
import com.incubyte.eventbooking.enums.UserRole;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    @Test
    void shouldCreateUserWithCorrectDetails() {

        User user = new User(
                "Rahul",
                "rahul@gmail.com",
                "hashedPassword"
        );

        assertEquals("Rahul", user.getName());
        assertEquals("rahul@gmail.com", user.getEmail());
        assertEquals("hashedPassword", user.getPassword());
        assertEquals(UserRole.CUSTOMER, user.getRole());
    }

    @Test
void shouldUpdateUserDetails() {

    User user = new User(
            "Rahul",
            "rahul@gmail.com",
            "oldPassword"
    );

    user.setName("Amit");
    user.setEmail("amit@gmail.com");
    user.setPassword("newPassword");

    assertEquals("Amit", user.getName());
    assertEquals("amit@gmail.com", user.getEmail());
    assertEquals("newPassword", user.getPassword());
}
@Test
void shouldCreateUserUsingDefaultConstructor() {

    User user = new User();

    assertEquals(null, user.getId());
    assertEquals(null, user.getName());
    assertEquals(null, user.getEmail());
    assertEquals(null, user.getPassword());
    assertEquals(UserRole.CUSTOMER, user.getRole());
}



}