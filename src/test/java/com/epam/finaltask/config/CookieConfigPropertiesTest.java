package com.epam.finaltask.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookieConfigPropertiesTest {

    @Test
    void gettersAndSetters_WorkAsExpected() {
        CookieConfigProperties properties = new CookieConfigProperties();

        properties.setSecure(true);
        properties.setSameSite("None");

        assertTrue(properties.isSecure());
        assertEquals("None", properties.getSameSite());

        properties.setSecure(false);
        assertFalse(properties.isSecure());
    }
}
