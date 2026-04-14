package com.epam.finaltask.service.oauth2;


import com.epam.finaltask.dto.auth.LoginResponse;
import com.epam.finaltask.dto.auth.OAuth2TokenResponse;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.oauth2.OAuth2AuthenticationException;
import com.epam.finaltask.model.AuthProvider;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.service.jwt.JwtTokenService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleOAuth2Service {
    private final JwtTokenService jwtService;
    private final UserRepository userRepository;
    private final GoogleOAuth2Client googleOAuth2Client;

    @Transactional
    public LoginResponse authenticateFromCode(String code) {
        OAuth2TokenResponse tokens = googleOAuth2Client.exchangeCodeForToken(code);
        UserDTO userInfo = googleOAuth2Client.getUserInfo(tokens);
        return authenticateUser(userInfo, tokens);
    }

    @Transactional
    public Authentication authenticateFromOAuth2Principal(Authentication oauth2Authentication) {
        if (!(oauth2Authentication.getPrincipal() instanceof OAuth2User oauth2User)) {
            throw new OAuth2AuthenticationException("Unsupported OAuth2 principal.");
        }

        Map<String, Object> attributes = oauth2User.getAttributes();
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException("Google account email is not available.");
        }

        UserDTO userInfo = UserDTO.builder()
                .email(email)
                .username(name)
                .build();

        User userEntity = userRepository.findUserByEmail(email)
                .map(this::validateExistingUser)
                .orElseGet(() -> createNewUser(userInfo));

        return createOAuth2Authentication(userEntity);
    }

    private LoginResponse authenticateUser(UserDTO userInfo, OAuth2TokenResponse tokens) {
        User userEntity = userRepository.findUserByEmail(userInfo.getEmail())
                .map(this::validateExistingUser)
                .orElseGet(() -> createNewUser(userInfo));

        Authentication authentication = createOAuth2Authentication(userEntity);
        String accessToken = jwtService.generateToken(authentication);
        String refreshToken = jwtService.generateRefreshToken(authentication);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken == null ? tokens.getRefreshToken() : refreshToken)
                .user(toUserDto(userEntity))
                .build();
    }

    private User validateExistingUser(User user) {
        if (!user.isActive()) {
            throw new OAuth2AuthenticationException("Account is blocked.");
        }
        if (user.getProvider() != AuthProvider.GOOGLE) {
            throw new OAuth2AuthenticationException(
                    "Account already exists with " + user.getProvider() + " provider."
            );
        }
        return user;
    }

    private User createNewUser(UserDTO userInfo) {
        String[] nameParts = splitName(userInfo.getUsername());
        String username = buildUniqueUsername(userInfo);

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setFirstName(nameParts[0]);
        newUser.setLastName(nameParts[1]);
        newUser.setEmail(userInfo.getEmail());
        newUser.setProvider(AuthProvider.GOOGLE);
        newUser.setRole(Role.USER);
        newUser.setBalance(BigDecimal.ZERO);
        newUser.setActive(true);

        return userRepository.save(newUser);
    }

    private Authentication createOAuth2Authentication(User user) {
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    private UserDTO toUserDto(User user) {
        return UserDTO.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .role(user.getRole().name())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .balance(user.getBalance().doubleValue())
                .active(user.isActive())
                .build();
    }

    private String[] splitName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return new String[]{"Google", "User"};
        }
        String[] parts = rawName.trim().split("\\s+", 2);
        if (parts.length == 1) {
            return new String[]{parts[0], "User"};
        }
        return new String[]{parts[0], parts[1]};
    }

    private String buildUniqueUsername(UserDTO userInfo) {
        String email = userInfo.getEmail();
        String localPart = (email != null && email.contains("@"))
                ? email.substring(0, email.indexOf('@'))
                : userInfo.getUsername();
        if (localPart == null || localPart.isBlank()) {
            localPart = "google_user";
        }
        String normalized = localPart.replaceAll("[^a-zA-Z0-9._-]", "_");
        String candidate = normalized;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = normalized + "_" + suffix++;
        }
        return candidate;
    }

}
