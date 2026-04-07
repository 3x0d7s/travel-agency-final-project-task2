package com.epam.finaltask.config.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InMemoryAuthenticationProviderConfigTest {

    @Test
    void userDetailsService_CreatesDefaultUsers() {
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode("User123!")).thenReturn("enc-user");
        when(encoder.encode("Manager123!")).thenReturn("enc-manager");
        when(encoder.encode("Admin123!")).thenReturn("enc-admin");

        InMemoryAuthenticationProviderConfig config = new InMemoryAuthenticationProviderConfig(encoder);
        UserDetailsService uds = config.userDetailsService();

        assertEquals("user", uds.loadUserByUsername("user").getUsername());
        assertTrue(uds.loadUserByUsername("user").getAuthorities().stream()
                .anyMatch(a -> "ROLE_USER".equals(a.getAuthority())));
        assertTrue(uds.loadUserByUsername("manager").getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority())));
        assertTrue(uds.loadUserByUsername("admin").getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
    }

    @Test
    void authenticationProvider_ReturnsDaoProvider() {
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        InMemoryAuthenticationProviderConfig config = new InMemoryAuthenticationProviderConfig(encoder);
        UserDetailsService uds = username -> org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("encoded")
                .roles("USER")
                .build();

        AuthenticationProvider provider = config.authenticationProvider(uds);

        assertTrue(provider instanceof DaoAuthenticationProvider);
    }
}
