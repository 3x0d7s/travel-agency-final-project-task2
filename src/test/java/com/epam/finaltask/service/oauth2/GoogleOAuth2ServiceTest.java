package com.epam.finaltask.service.oauth2;

import com.epam.finaltask.dto.auth.LoginResponse;
import com.epam.finaltask.dto.auth.OAuth2TokenResponse;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.oauth2.OAuth2AuthenticationException;
import com.epam.finaltask.model.AuthProvider;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.service.jwt.JwtTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoogleOAuth2ServiceTest {

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GoogleOAuth2Client googleOAuth2Client;

    @Mock
    private Authentication oauth2Authentication;

    @Mock
    private OAuth2User oauth2User;

    @Test
    void authenticateFromCode_ExistingGoogleUser_ReturnsLoginResponse() {
        GoogleOAuth2Service service = new GoogleOAuth2Service(jwtTokenService, userRepository, googleOAuth2Client);

        OAuth2TokenResponse tokenResponse = OAuth2TokenResponse.builder()
                .accessToken("google-access")
                .refreshToken("google-refresh")
                .build();
        UserDTO googleUser = UserDTO.builder()
                .email("john@example.com")
                .username("John Doe")
                .build();
        when(googleOAuth2Client.exchangeCodeForToken("code-123")).thenReturn(tokenResponse);
        when(googleOAuth2Client.getUserInfo(tokenResponse)).thenReturn(googleUser);

        User existing = new User();
        existing.setId(UUID.randomUUID());
        existing.setUsername("john");
        existing.setEmail("john@example.com");
        existing.setProvider(AuthProvider.GOOGLE);
        existing.setRole(Role.USER);
        existing.setBalance(BigDecimal.ZERO);
        existing.setActive(true);
        when(userRepository.findUserByEmail("john@example.com")).thenReturn(Optional.of(existing));
        when(jwtTokenService.generateToken(any(Authentication.class))).thenReturn("app-access");
        when(jwtTokenService.generateRefreshToken(any(Authentication.class))).thenReturn(null);

        LoginResponse response = service.authenticateFromCode("code-123");

        assertEquals("app-access", response.getAccessToken());
        assertEquals("google-refresh", response.getRefreshToken());
        assertEquals("john", response.getUser().getUsername());
    }

    @Test
    void authenticateFromCode_BlockedUser_ThrowsException() {
        GoogleOAuth2Service service = new GoogleOAuth2Service(jwtTokenService, userRepository, googleOAuth2Client);

        OAuth2TokenResponse tokenResponse = OAuth2TokenResponse.builder()
                .accessToken("google-access")
                .refreshToken("google-refresh")
                .build();
        UserDTO googleUser = UserDTO.builder()
                .email("blocked@example.com")
                .username("Blocked User")
                .build();
        when(googleOAuth2Client.exchangeCodeForToken("code-123")).thenReturn(tokenResponse);
        when(googleOAuth2Client.getUserInfo(tokenResponse)).thenReturn(googleUser);

        User blocked = new User();
        blocked.setEmail("blocked@example.com");
        blocked.setProvider(AuthProvider.GOOGLE);
        blocked.setRole(Role.USER);
        blocked.setBalance(BigDecimal.ZERO);
        blocked.setActive(false);
        when(userRepository.findUserByEmail("blocked@example.com")).thenReturn(Optional.of(blocked));

        assertThrows(OAuth2AuthenticationException.class, () -> service.authenticateFromCode("code-123"));
    }

    @Test
    void authenticateFromOAuth2Principal_UnsupportedPrincipal_ThrowsException() {
        GoogleOAuth2Service service = new GoogleOAuth2Service(jwtTokenService, userRepository, googleOAuth2Client);
        when(oauth2Authentication.getPrincipal()).thenReturn("not-oauth-user");

        assertThrows(OAuth2AuthenticationException.class,
                () -> service.authenticateFromOAuth2Principal(oauth2Authentication));
    }

    @Test
    void authenticateFromOAuth2Principal_MissingEmail_ThrowsException() {
        GoogleOAuth2Service service = new GoogleOAuth2Service(jwtTokenService, userRepository, googleOAuth2Client);
        when(oauth2Authentication.getPrincipal()).thenReturn(oauth2User);
        when(oauth2User.getAttributes()).thenReturn(Map.of("name", "No Email"));

        assertThrows(OAuth2AuthenticationException.class,
                () -> service.authenticateFromOAuth2Principal(oauth2Authentication));
    }

    @Test
    void authenticateFromOAuth2Principal_ExistingUserWithDifferentProvider_ThrowsException() {
        GoogleOAuth2Service service = new GoogleOAuth2Service(jwtTokenService, userRepository, googleOAuth2Client);
        when(oauth2Authentication.getPrincipal()).thenReturn(oauth2User);
        when(oauth2User.getAttributes()).thenReturn(Map.of(
                "email", "local@example.com",
                "name", "Local User"
        ));

        User localUser = new User();
        localUser.setProvider(AuthProvider.LOCAL);
        localUser.setActive(true);
        when(userRepository.findUserByEmail("local@example.com")).thenReturn(Optional.of(localUser));

        assertThrows(OAuth2AuthenticationException.class,
                () -> service.authenticateFromOAuth2Principal(oauth2Authentication));
    }

    @Test
    void authenticateFromOAuth2Principal_NewUser_CreatesUniqueUsername() {
        GoogleOAuth2Service service = new GoogleOAuth2Service(jwtTokenService, userRepository, googleOAuth2Client);
        when(oauth2Authentication.getPrincipal()).thenReturn(oauth2User);
        when(oauth2User.getAttributes()).thenReturn(Map.of(
                "email", "john.doe@gmail.com",
                "name", "John Doe"
        ));
        when(userRepository.findUserByEmail("john.doe@gmail.com")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("john.doe")).thenReturn(true);
        when(userRepository.existsByUsername("john.doe_1")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Authentication authentication = service.authenticateFromOAuth2Principal(oauth2Authentication);

        User principal = (User) authentication.getPrincipal();
        assertEquals("john.doe_1", principal.getUsername());
        assertEquals("John", principal.getFirstName());
        assertEquals("Doe", principal.getLastName());
        assertEquals(AuthProvider.GOOGLE, principal.getProvider());
        assertTrue(principal.isActive());
    }
}
