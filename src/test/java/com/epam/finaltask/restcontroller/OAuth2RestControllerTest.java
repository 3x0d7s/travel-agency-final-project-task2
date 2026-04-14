package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.auth.LoginResponse;
import com.epam.finaltask.dto.auth.OAuth2CodeOnTokenRequest;
import com.epam.finaltask.service.oauth2.GoogleOAuth2Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OAuth2RestControllerTest {

    @Mock
    private GoogleOAuth2Service oAuth2Service;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(new OAuth2RestController(oAuth2Service)).build();
    }

    @Test
    void exchangeGoogleCode_ValidCode_Returns200WithLoginResponse() throws Exception {
        OAuth2CodeOnTokenRequest request = OAuth2CodeOnTokenRequest.builder()
                .code("google-auth-code")
                .build();

        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken("access-jwt")
                .refreshToken("refresh-jwt")
                .build();

        when(oAuth2Service.authenticateFromCode("google-auth-code")).thenReturn(loginResponse);

        mockMvc.perform(post("/api/auth/oauth2/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("OK"))
                .andExpect(jsonPath("$.statusMessage").value("Google OAuth2 login successful"))
                .andExpect(jsonPath("$.results.accessToken").value("access-jwt"));
    }

    @Test
    void exchangeGoogleCode_NullLoginResponse_Returns401() throws Exception {
        OAuth2CodeOnTokenRequest request = OAuth2CodeOnTokenRequest.builder()
                .code("bad-code")
                .build();

        when(oAuth2Service.authenticateFromCode("bad-code")).thenReturn(null);

        mockMvc.perform(post("/api/auth/oauth2/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statusMessage").value("OAuth2 authentication failed"));
    }

    @Test
    void exchangeGoogleCode_NullAccessToken_Returns401() throws Exception {
        OAuth2CodeOnTokenRequest request = OAuth2CodeOnTokenRequest.builder()
                .code("no-token-code")
                .build();

        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken(null)
                .refreshToken("refresh-jwt")
                .build();

        when(oAuth2Service.authenticateFromCode("no-token-code")).thenReturn(loginResponse);

        mockMvc.perform(post("/api/auth/oauth2/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
