package com.epam.finaltask.service;

import com.epam.finaltask.config.JwtTokenConfigProperties;
import com.epam.finaltask.service.jwt.JwtTokenServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenServiceImplTest {

    private static final String TEST_SECRET = "ZGV2LWp3dC1zZWNyZXQta2V5LTMyLWJ5dGVzLWxvbmchIQ==";

    @Test
    void generateAndParseToken_ReturnsExpectedUsername() {
        JwtTokenConfigProperties config = new JwtTokenConfigProperties();
        config.setSecretKey(TEST_SECRET);
        config.setExpiration(60_000L);
        JwtTokenServiceImpl service = new JwtTokenServiceImpl(config);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("traveler", "password");

        String token = service.generateToken(authentication);

        assertTrue(service.validateToken(token));
        assertEquals("traveler", service.getUsernameFromToken(token));
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        JwtTokenConfigProperties config = new JwtTokenConfigProperties();
        config.setSecretKey(TEST_SECRET);
        config.setExpiration(60_000L);
        JwtTokenServiceImpl service = new JwtTokenServiceImpl(config);

        assertFalse(service.validateToken("not-a-jwt"));
    }
}
