package com.epam.finaltask.service.jwt;

import com.epam.finaltask.config.JwtTokenConfigProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Service
public class JwtTokenServiceImpl implements JwtTokenService {
    private static final String TOKEN_TYPE_CLAIM = "typ";
    private static final String ACCESS_TOKEN_TYPE = "access";
    private static final String REFRESH_TOKEN_TYPE = "refresh";

    private final JwtTokenConfigProperties jwtProperties;

    public String generateToken(Authentication authentication) {
        return generateToken(authentication.getName(), jwtProperties.getExpiration(), ACCESS_TOKEN_TYPE);
    }

    public String generateRefreshToken(Authentication authentication) {
        return generateToken(authentication.getName(), jwtProperties.getRefreshTokenExpiration(), REFRESH_TOKEN_TYPE);
    }

    public String generateAccessToken(String username) {
        return generateToken(username, jwtProperties.getExpiration(), ACCESS_TOKEN_TYPE);
    }

    public String generateRefreshToken(String username) {
        return generateToken(username, jwtProperties.getRefreshTokenExpiration(), REFRESH_TOKEN_TYPE);
    }

    private String generateToken(String username, long expiration, String tokenType) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(username)
                .claim(TOKEN_TYPE_CLAIM, tokenType)
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        return validateTokenByType(token, ACCESS_TOKEN_TYPE);
    }

    public boolean validateRefreshToken(String token) {
        return validateTokenByType(token, REFRESH_TOKEN_TYPE);
    }

    public int getAccessTokenLifetimeSeconds() {
        return Math.toIntExact(TimeUnit.MILLISECONDS.toSeconds(jwtProperties.getExpiration()));
    }

    private boolean validateTokenByType(String token, String expectedTokenType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String actualType = claims.get(TOKEN_TYPE_CLAIM, String.class);
            return expectedTokenType.equals(actualType);
        } catch (Exception ex) {
            return false;
        }
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecretKey());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
