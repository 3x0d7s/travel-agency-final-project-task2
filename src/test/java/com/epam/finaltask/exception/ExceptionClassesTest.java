package com.epam.finaltask.exception;

import com.epam.finaltask.exception.oauth2.GoogleOAuth2CodeForTokenExchangeException;
import com.epam.finaltask.exception.oauth2.GoogleOAuth2FetchUserInfoException;
import com.epam.finaltask.exception.oauth2.OAuth2AuthenticationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ExceptionClassesTest {

    @Test
    void createUserException_NoArg_HasNullMessage() {
        CreateUserException ex = new CreateUserException();
        assertNull(ex.getMessage());
    }

    @Test
    void createUserException_WithMessage_StoresMessage() {
        CreateUserException ex = new CreateUserException("user creation failed");
        assertEquals("user creation failed", ex.getMessage());
    }

    @Test
    void insufficientBalanceException_WithMessage_StoresMessage() {
        InsufficientBalanceException ex = new InsufficientBalanceException("not enough balance");
        assertEquals("not enough balance", ex.getMessage());
    }

    @Test
    void googleOAuth2CodeForTokenExchangeException_WithMessage_StoresMessage() {
        GoogleOAuth2CodeForTokenExchangeException ex =
                new GoogleOAuth2CodeForTokenExchangeException("code exchange error");
        assertEquals("code exchange error", ex.getMessage());
    }

    @Test
    void googleOAuth2CodeForTokenExchangeException_WithMessageAndCause_StoresBoth() {
        Throwable cause = new RuntimeException("root cause");
        GoogleOAuth2CodeForTokenExchangeException ex =
                new GoogleOAuth2CodeForTokenExchangeException("code exchange error", cause);
        assertEquals("code exchange error", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void googleOAuth2FetchUserInfoException_WithMessage_StoresMessage() {
        GoogleOAuth2FetchUserInfoException ex =
                new GoogleOAuth2FetchUserInfoException("fetch error");
        assertEquals("fetch error", ex.getMessage());
    }

    @Test
    void googleOAuth2FetchUserInfoException_WithMessageAndCause_StoresBoth() {
        Throwable cause = new RuntimeException("root cause");
        GoogleOAuth2FetchUserInfoException ex =
                new GoogleOAuth2FetchUserInfoException("fetch error", cause);
        assertEquals("fetch error", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void oAuth2AuthenticationException_WithMessage_StoresMessage() {
        OAuth2AuthenticationException ex = new OAuth2AuthenticationException("auth error");
        assertEquals("auth error", ex.getMessage());
    }

    @Test
    void oAuth2AuthenticationException_WithMessageAndCause_StoresBoth() {
        Throwable cause = new RuntimeException("root cause");
        OAuth2AuthenticationException ex = new OAuth2AuthenticationException("auth error", cause);
        assertEquals("auth error", ex.getMessage());
        assertSame(cause, ex.getCause());
    }
}
