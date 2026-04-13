package com.epam.finaltask.exception.oauth2;


import com.epam.finaltask.dto.api.ApiResponse;
import io.swagger.v3.oas.annotations.Hidden;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Hidden
@RestControllerAdvice
public class OAuth2ExceptionHandler {

    @ExceptionHandler({
            GoogleOAuth2CodeForTokenExchangeException.class,
            GoogleOAuth2FetchUserInfoException.class,
            OAuth2AuthenticationException.class,
    })
    public ResponseEntity<ApiResponse<Object>> handleGoogleOAuth2CodeForTokenExchangeException(Exception ex) {
        return ResponseEntity.badRequest().body(
                ApiResponse.of(HttpStatus.UNAUTHORIZED, ex.getMessage(), null)
        );
    }

}
