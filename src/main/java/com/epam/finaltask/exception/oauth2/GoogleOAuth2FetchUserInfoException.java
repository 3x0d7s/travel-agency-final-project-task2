package com.epam.finaltask.exception.oauth2;

public class GoogleOAuth2FetchUserInfoException extends RuntimeException {
    public GoogleOAuth2FetchUserInfoException(String message) {
        super(message);
    }

    public GoogleOAuth2FetchUserInfoException(String message, Throwable cause) {
        super(message, cause);
    }
}
