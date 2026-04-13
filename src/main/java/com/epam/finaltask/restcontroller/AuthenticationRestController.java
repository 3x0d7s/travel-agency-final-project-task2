package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.api.ApiResponse;
import com.epam.finaltask.dto.auth.LoginRequest;
import com.epam.finaltask.dto.auth.RefreshTokenRequest;
import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationRestController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDTO>> register(@Valid @RequestBody CreateUserDTO createUserDTO)
            throws CreateUserException {
        UserDTO created = userService.register(createUserDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.of(HttpStatus.CREATED, "User registered successfully", created)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String accessToken = jwtTokenService.generateToken(authentication);
        String refreshToken = jwtTokenService.generateRefreshToken(authentication);
        return ResponseEntity.ok(
                ApiResponse.of(
                        HttpStatus.OK,
                        "Login successful",
                        Map.of("token", accessToken, "refreshToken", refreshToken)
                )
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Map<String, String>>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        String refreshToken = request.getRefreshToken();
        if (!jwtTokenService.validateRefreshToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.of(HttpStatus.UNAUTHORIZED, "Invalid refresh token", null)
            );
        }

        String username = jwtTokenService.getUsernameFromToken(refreshToken);
        String newAccessToken = jwtTokenService.generateAccessToken(username);
        String newRefreshToken = jwtTokenService.generateRefreshToken(username);

        return ResponseEntity.ok(
                ApiResponse.of(
                        HttpStatus.OK,
                        "Token refreshed successfully",
                        Map.of("token", newAccessToken, "refreshToken", newRefreshToken)
                )
        );
    }
}
