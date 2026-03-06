package com.taskflow.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ModelConstructorTests {

    @Test
    void user_defaultConstructor() {
        User u = new User();
        assertNotNull(u);
    }

    @Test
    void appointment_defaultConstructor() {
        Appointment a = new Appointment();
        assertNotNull(a);
    }

    @Test
    void user_constructorWithoutPassword_setsFields() {
        User u = new User(1, "Alice", "alice@test.com", "USER");
        assertEquals(1, u.getId());
        assertEquals("Alice", u.getName());
        assertEquals("alice@test.com", u.getEmail());
        assertEquals("USER", u.getRole());
    }

    @Test
    void user_constructorWithPassword_setsFields() {
        User u = new User(2, "Bob", "bob@test.com", "secret", "ADMIN");

        assertEquals(2, u.getId());
        assertEquals("Bob", u.getName());
        assertEquals("bob@test.com", u.getEmail());
        assertEquals("secret", u.getPassword());
        assertEquals("ADMIN", u.getRole());
    }


}
