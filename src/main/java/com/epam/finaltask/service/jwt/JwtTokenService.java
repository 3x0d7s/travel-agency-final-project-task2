package com.epam.finaltask.service.jwt;

import org.springframework.security.core.Authentication;

public interface JwtTokenService {
    String generateToken(Authentication authentication);

    String generateRefreshToken(Authentication authentication);

    String generateAccessToken(String username);

    String generateRefreshToken(String username);

    String getUsernameFromToken(String token);

    boolean validateToken(String token);

    boolean validateRefreshToken(String token);

    int getAccessTokenLifetimeSeconds();
}
