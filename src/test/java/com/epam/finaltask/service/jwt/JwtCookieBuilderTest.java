package com.epam.finaltask.service.jwt;

import com.epam.finaltask.config.CookieConfigProperties;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtCookieBuilderTest {

    @Test
    void constructorWithValue_UsesExpectedDefaults() {
        JwtCookieBuilder builder = new JwtCookieBuilder("token");

        assertEquals("token", builder.getValue());
        assertEquals(3600, builder.getMaxAge());
        assertTrue(builder.isSecure());
        assertEquals("token", builder.getSameSite());
    }

    @Test
    void buildFromEnvironmentProperties_UsesPropertiesValues() {
        CookieConfigProperties properties = new CookieConfigProperties();
        properties.setSecure(false);
        properties.setSameSite("Lax");

        Cookie cookie = JwtCookieBuilder.buildFromEnvironmentProperties("jwt-value", 1200, properties);

        assertEquals("jwt", cookie.getName());
        assertEquals("jwt-value", cookie.getValue());
        assertEquals(1200, cookie.getMaxAge());
        assertEquals("/", cookie.getPath());
        assertFalse(cookie.getSecure());
        assertTrue(cookie.isHttpOnly());
        assertEquals("Lax", cookie.getAttribute("SameSite"));
    }

    @Test
    void buildEmpty_CreatesExpiredCookie() {
        Cookie cookie = JwtCookieBuilder.buildEmpty();

        assertEquals("jwt", cookie.getName());
        assertNull(cookie.getValue());
        assertEquals(0, cookie.getMaxAge());
        assertFalse(cookie.getSecure());
        assertEquals("", cookie.getAttribute("SameSite"));
    }

    @Test
    void build_UsesBuilderState() {
        JwtCookieBuilder builder = new JwtCookieBuilder("ignored");
        builder.setValue("actual-value");
        builder.setMaxAge(42);
        builder.setSecure(false);
        builder.setSameSite("None");

        Cookie cookie = builder.build();

        assertEquals("actual-value", cookie.getValue());
        assertEquals(42, cookie.getMaxAge());
        assertFalse(cookie.getSecure());
        assertEquals("None", cookie.getAttribute("SameSite"));
    }
}
