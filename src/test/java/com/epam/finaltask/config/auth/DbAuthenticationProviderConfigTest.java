package com.epam.finaltask.config.auth;

import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DbAuthenticationProviderConfigTest {

    @Test
    void userDetailsService_LoadsUserFromRepository() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        DbAuthenticationProviderConfig config = new DbAuthenticationProviderConfig(repository, encoder);
        UserDetailsService uds = config.userDetailsService();

        User user = new User();
        user.setUsername("traveler");
        user.setPassword("encoded");
        user.setRole(Role.USER);
        user.setActive(true);
        user.setBalance(BigDecimal.ZERO);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john@doe.com");

        when(repository.findUserByUsername("traveler")).thenReturn(Optional.of(user));

        assertEquals("traveler", uds.loadUserByUsername("traveler").getUsername());
    }

    @Test
    void userDetailsService_UserMissing_ThrowsException() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        DbAuthenticationProviderConfig config = new DbAuthenticationProviderConfig(repository, encoder);
        UserDetailsService uds = config.userDetailsService();

        when(repository.findUserByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> uds.loadUserByUsername("missing"));
    }

    @Test
    void authenticationProvider_ReturnsDaoProvider() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        DbAuthenticationProviderConfig config = new DbAuthenticationProviderConfig(repository, encoder);
        UserDetailsService uds = username -> org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("encoded")
                .roles("USER")
                .build();

        AuthenticationProvider provider = config.authenticationProvider(uds);

        assertTrue(provider instanceof DaoAuthenticationProvider);
    }
}
