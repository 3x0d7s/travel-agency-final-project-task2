package com.epam.finaltask.exception;

import com.epam.finaltask.dto.api.ApiResponse;
import com.epam.finaltask.exception.oauth2.GoogleOAuth2CodeForTokenExchangeException;
import com.epam.finaltask.exception.oauth2.GoogleOAuth2FetchUserInfoException;
import com.epam.finaltask.exception.oauth2.OAuth2AuthenticationException;
import com.epam.finaltask.exception.oauth2.OAuth2ExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OAuth2ExceptionHandlerTest {

    private final OAuth2ExceptionHandler handler = new OAuth2ExceptionHandler();

    @Test
    void handleGoogleOAuth2CodeForTokenExchangeException_Returns400WithUnauthorizedStatus() {
        GoogleOAuth2CodeForTokenExchangeException ex =
                new GoogleOAuth2CodeForTokenExchangeException("token exchange failed");

        ResponseEntity<ApiResponse<Object>> response =
                handler.handleGoogleOAuth2CodeForTokenExchangeException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("UNAUTHORIZED", response.getBody().getStatusCode());
        assertEquals("token exchange failed", response.getBody().getStatusMessage());
    }

    @Test
    void handleGoogleOAuth2FetchUserInfoException_Returns400WithUnauthorizedStatus() {
        GoogleOAuth2FetchUserInfoException ex =
                new GoogleOAuth2FetchUserInfoException("fetch user info failed");

        ResponseEntity<ApiResponse<Object>> response =
                handler.handleGoogleOAuth2CodeForTokenExchangeException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("UNAUTHORIZED", response.getBody().getStatusCode());
        assertEquals("fetch user info failed", response.getBody().getStatusMessage());
    }

    @Test
    void handleOAuth2AuthenticationException_Returns400WithUnauthorizedStatus() {
        OAuth2AuthenticationException ex =
                new OAuth2AuthenticationException("authentication failed");

        ResponseEntity<ApiResponse<Object>> response =
                handler.handleGoogleOAuth2CodeForTokenExchangeException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("UNAUTHORIZED", response.getBody().getStatusCode());
        assertEquals("authentication failed", response.getBody().getStatusMessage());
    }
}
