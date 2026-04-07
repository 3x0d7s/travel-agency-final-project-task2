package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AuthWebController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AuthWebControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtTokenService jwtTokenService;

    @MockBean
    private AuthenticationProvider authenticationProvider;

    @Test
    void signIn_Guest_ReturnsSignInView() throws Exception {
        mockMvc.perform(get("/auth/sign-in"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/sign-in"));
    }

    @Test
    void signIn_Admin_RedirectsToAdminDashboard() throws Exception {
        UsernamePasswordAuthenticationToken admin = new UsernamePasswordAuthenticationToken(
                "admin", "password", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        mockMvc.perform(get("/auth/sign-in").principal(admin))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void signIn_Manager_RedirectsToManagerDashboard() throws Exception {
        UsernamePasswordAuthenticationToken manager = new UsernamePasswordAuthenticationToken(
                "manager", "password", List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));

        mockMvc.perform(get("/auth/sign-in").principal(manager))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manager/dashboard"));
    }

    @Test
    void signIn_User_RedirectsToUserDashboard() throws Exception {
        UsernamePasswordAuthenticationToken user = new UsernamePasswordAuthenticationToken(
                "user", "password", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        mockMvc.perform(get("/auth/sign-in").principal(user))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/dashboard"));
    }

    @Test
    void signUp_Guest_ReturnsSignUpView() throws Exception {
        mockMvc.perform(get("/auth/sign-up"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/sign-up"));
    }

    @Test
    void signUp_Admin_RedirectsToAdminDashboard() throws Exception {
        UsernamePasswordAuthenticationToken admin = new UsernamePasswordAuthenticationToken(
                "admin", "password", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        mockMvc.perform(get("/auth/sign-up").principal(admin))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void register_BindingErrors_ReturnsSignUpView() throws Exception {
        mockMvc.perform(post("/auth/sign-up")
                        .with(csrf())
                        .param("firstname", "")
                        .param("lastname", "")
                        .param("username", "")
                        .param("email", "bad")
                        .param("password", "weak")
                        .param("repeatPassword", "different"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/sign-up"));
    }

    @Test
    void register_ValidPayload_RedirectsWithFlashMessage() throws Exception {
        when(userService.register(any())).thenReturn(new UserDTO());

        mockMvc.perform(post("/auth/sign-up")
                        .with(csrf())
                        .param("firstname", "John")
                        .param("lastname", "Doe")
                        .param("username", "traveler")
                        .param("email", "traveler@mail.com")
                        .param("password", "StrongPass1!")
                        .param("repeatPassword", "StrongPass1!")
                        .param("phoneNumber", "+380501112233"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/sign-in?registered"))
                .andExpect(flash().attribute("registeredMessageKey", "auth.registration.success"));
    }

    @Test
    void register_ServiceValidationFailure_ReturnsSignUpView() throws Exception {
        when(userService.register(any())).thenThrow(new CreateUserException("bad data"));

        mockMvc.perform(post("/auth/sign-up")
                        .with(csrf())
                        .param("firstname", "John")
                        .param("lastname", "Doe")
                        .param("username", "traveler")
                        .param("email", "traveler@mail.com")
                        .param("password", "StrongPass1!")
                        .param("repeatPassword", "StrongPass1!")
                        .param("phoneNumber", "+380501112233"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/sign-up"));
    }
}
