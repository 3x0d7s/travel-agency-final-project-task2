package com.epam.finaltask.config;

import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.oauth2.GoogleOAuth2Service;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class SecurityConfigTest {

    @Test
    void resolveWebSuccessTarget_AdminRole_RoutesToAdminDashboard() throws Exception {
        SecurityConfig config = new SecurityConfig(
                mock(JwtAuthenticationFilter.class),
                mock(AuthenticationProvider.class),
                mock(JwtTokenService.class),
                mock(GoogleOAuth2Service.class)
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        Method method = SecurityConfig.class.getDeclaredMethod("resolveWebSuccessTarget", org.springframework.security.core.Authentication.class);
        method.setAccessible(true);
        String target = (String) method.invoke(config, auth);

        assertEquals("/admin/dashboard", target);
    }

    @Test
    void resolveWebSuccessTarget_ManagerRole_RoutesToManagerDashboard() throws Exception {
        SecurityConfig config = new SecurityConfig(
                mock(JwtAuthenticationFilter.class),
                mock(AuthenticationProvider.class),
                mock(JwtTokenService.class),
                mock(GoogleOAuth2Service.class)
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "manager", "n/a", List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));

        Method method = SecurityConfig.class.getDeclaredMethod("resolveWebSuccessTarget", org.springframework.security.core.Authentication.class);
        method.setAccessible(true);
        String target = (String) method.invoke(config, auth);

        assertEquals("/manager/dashboard", target);
    }

    @Test
    void resolveWebSuccessTarget_UserRole_RoutesToUserDashboard() throws Exception {
        SecurityConfig config = new SecurityConfig(
                mock(JwtAuthenticationFilter.class),
                mock(AuthenticationProvider.class),
                mock(JwtTokenService.class),
                mock(GoogleOAuth2Service.class)
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "user", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        Method method = SecurityConfig.class.getDeclaredMethod("resolveWebSuccessTarget", org.springframework.security.core.Authentication.class);
        method.setAccessible(true);
        String target = (String) method.invoke(config, auth);

        assertEquals("/user/dashboard", target);
    }
}
