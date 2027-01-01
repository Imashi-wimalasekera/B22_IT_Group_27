package com.group.api;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ApiClientTest {
    @Test
    void loginRejectsUnsupportedApplication() {
        assertThrows(IllegalArgumentException.class,
                () -> ApiClient.login("clinet", "user", "password"));
    }
}
