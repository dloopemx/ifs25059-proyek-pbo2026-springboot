package org.delcom.ifs25059springbootcompetia.adapter.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {
    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();

    @Test void hashIsSaltedBcryptAndVerifiable() {
        String first = hasher.hash("RahasiaKuat123");
        String second = hasher.hash("RahasiaKuat123");
        assertTrue(first.startsWith("$2"));
        assertEquals(60, first.length());
        assertNotEquals(first, second);
        assertTrue(hasher.matches("RahasiaKuat123", first));
        assertFalse(hasher.matches("salah-password", first));
    }

    @Test void nullValuesNeverMatch() {
        assertFalse(hasher.matches(null, hasher.hash("x12345678")));
        assertFalse(hasher.matches("x12345678", null));
    }
}
