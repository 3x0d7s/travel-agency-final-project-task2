package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.auth.LoginRequest;
import com.epam.finaltask.dto.auth.RefreshTokenRequest;
import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.user.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthenticationRestControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenService jwtTokenService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(
                new AuthenticationRestController(userService, authenticationManager, jwtTokenService)
        ).build();
    }

    @Test
    void register_ValidPayload_Returns201WithUser() throws Exception {
        CreateUserDTO createDto = new CreateUserDTO();
        createDto.setFirstname("Jane");
        createDto.setLastname("Doe");
        createDto.setUsername("janedoe");
        createDto.setEmail("jane@example.com");
        createDto.setPassword("Secret1!");
        createDto.setRepeatPassword("Secret1!");

        UserDTO createdUser = UserDTO.builder().username("janedoe").email("jane@example.com").build();
        when(userService.register(any(CreateUserDTO.class))).thenReturn(createdUser);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value("CREATED"))
                .andExpect(jsonPath("$.results.username").value("janedoe"));
    }

    @Test
    void login_ValidCredentials_Returns200WithTokens() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("Password1!");

        Authentication auth = new UsernamePasswordAuthenticationToken("alice", null);
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtTokenService.generateToken(auth)).thenReturn("access-jwt");
        when(jwtTokenService.generateRefreshToken(auth)).thenReturn("refresh-jwt");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("OK"))
                .andExpect(jsonPath("$.results.token").value("access-jwt"))
                .andExpect(jsonPath("$.results.refreshToken").value("refresh-jwt"));
    }

    @Test
    void refreshToken_ValidToken_Returns200WithNewTokens() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("valid-refresh-token");

        when(jwtTokenService.validateRefreshToken("valid-refresh-token")).thenReturn(true);
        when(jwtTokenService.getUsernameFromToken("valid-refresh-token")).thenReturn("alice");
        when(jwtTokenService.generateAccessToken("alice")).thenReturn("new-access");
        when(jwtTokenService.generateRefreshToken(anyString())).thenReturn("new-refresh");

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.token").value("new-access"))
                .andExpect(jsonPath("$.results.refreshToken").value("new-refresh"));
    }

    @Test
    void refreshToken_InvalidToken_Returns401() throws Exception {
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("expired-token");

        when(jwtTokenService.validateRefreshToken("expired-token")).thenReturn(false);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statusMessage").value("Invalid refresh token"));
    }
}
