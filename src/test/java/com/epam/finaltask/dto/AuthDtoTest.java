package com.epam.finaltask.dto;

import com.epam.finaltask.dto.auth.LoginRequest;
import com.epam.finaltask.dto.auth.LoginResponse;
import com.epam.finaltask.dto.auth.OAuth2CodeOnTokenRequest;
import com.epam.finaltask.dto.auth.OAuth2TokenResponse;
import com.epam.finaltask.dto.auth.RefreshTokenRequest;
import com.epam.finaltask.dto.user.UserDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AuthDtoTest {

    @Test
    void loginRequest_GettersAndSetters() {
        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("Secret1!");

        assertEquals("alice", req.getUsername());
        assertEquals("Secret1!", req.getPassword());
    }

    @Test
    void loginResponse_BuilderAndGetters() {
        UserDTO user = new UserDTO();
        user.setUsername("bob");

        LoginResponse response = LoginResponse.builder()
                .accessToken("access-jwt")
                .refreshToken("refresh-jwt")
                .csrfToken("csrf-xyz")
                .user(user)
                .build();

        assertEquals("access-jwt", response.getAccessToken());
        assertEquals("refresh-jwt", response.getRefreshToken());
        assertEquals("csrf-xyz", response.getCsrfToken());
        assertEquals("bob", response.getUser().getUsername());
    }

    @Test
    void loginResponse_NoArgConstructor_CreatesEmptyInstance() {
        LoginResponse response = new LoginResponse();

        assertNull(response.getAccessToken());
        assertNull(response.getRefreshToken());
        assertNull(response.getCsrfToken());
        assertNull(response.getUser());
    }

    @Test
    void oAuth2CodeOnTokenRequest_GetterAndSetter() {
        OAuth2CodeOnTokenRequest req = new OAuth2CodeOnTokenRequest();
        req.setCode("google-code-123");

        assertEquals("google-code-123", req.getCode());
    }

    @Test
    void oAuth2CodeOnTokenRequest_BuilderSetsCode() {
        OAuth2CodeOnTokenRequest req = OAuth2CodeOnTokenRequest.builder()
                .code("builder-code")
                .build();

        assertEquals("builder-code", req.getCode());
    }

    @Test
    void oAuth2TokenResponse_BuilderAndGetters() {
        OAuth2TokenResponse response = OAuth2TokenResponse.builder()
                .accessToken("access")
                .refreshToken("refresh")
                .build();

        assertEquals("access", response.getAccessToken());
        assertEquals("refresh", response.getRefreshToken());
    }

    @Test
    void refreshTokenRequest_GetterAndSetter() {
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("my-refresh-token");

        assertEquals("my-refresh-token", req.getRefreshToken());
    }

    @Test
    void updateUserProfileDTO_GettersAndSetters() {
        com.epam.finaltask.dto.user.UpdateUserProfileDTO dto =
                new com.epam.finaltask.dto.user.UpdateUserProfileDTO();
        dto.setPhoneNumber("+380123456789");
        dto.setTopUpAmount(100.0);

        assertEquals("+380123456789", dto.getPhoneNumber());
        assertEquals(100.0, dto.getTopUpAmount());
    }

    @Test
    void updateUserProfileDTO_AllArgConstructor() {
        com.epam.finaltask.dto.user.UpdateUserProfileDTO dto =
                new com.epam.finaltask.dto.user.UpdateUserProfileDTO("+380111222333", 50.0);

        assertEquals("+380111222333", dto.getPhoneNumber());
        assertEquals(50.0, dto.getTopUpAmount());
    }
}
