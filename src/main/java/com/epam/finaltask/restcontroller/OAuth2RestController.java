package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.api.ApiResponse;
import com.epam.finaltask.dto.auth.LoginResponse;
import com.epam.finaltask.dto.auth.OAuth2CodeOnTokenRequest;
import com.epam.finaltask.service.oauth2.GoogleOAuth2Service;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import jakarta.servlet.http.Cookie;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/oauth2")
public class OAuth2RestController {
    private static final int ACCESS_TOKEN_COOKIE_MAX_AGE_SECONDS = 24 * 60 * 60;

    private final GoogleOAuth2Service oAuth2Service;

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<LoginResponse>> exchangeGoogleCode(
            @Valid @RequestBody OAuth2CodeOnTokenRequest request,
            HttpServletRequest httpServletRequest,
            HttpServletResponse response
    ) {
        LoginResponse loginResponse = oAuth2Service.authenticateFromCode(request.getCode());

        if (loginResponse == null || loginResponse.getAccessToken() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.of(HttpStatus.UNAUTHORIZED, "OAuth2 authentication failed", null)
            );
        }

        Cookie jwtCookie = new Cookie("jwt", loginResponse.getAccessToken());
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setSecure(httpServletRequest.isSecure());
        jwtCookie.setMaxAge(ACCESS_TOKEN_COOKIE_MAX_AGE_SECONDS);
        response.addCookie(jwtCookie);

        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Google OAuth2 login successful", loginResponse)
        );
    }

}
