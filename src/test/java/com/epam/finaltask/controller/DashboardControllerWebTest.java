package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.user.UserService;
import com.epam.finaltask.service.voucher.VoucherService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DashboardController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class DashboardControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private VoucherService voucherService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtTokenService jwtTokenService;

    @MockBean
    private AuthenticationProvider authenticationProvider;

    private UsernamePasswordAuthenticationToken authenticatedUser() {
        return new UsernamePasswordAuthenticationToken(
                "traveler",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    @Test
    void userDashboard_LoadsProfileFormAndVouchers() throws Exception {
        UserDTO user = UserDTO.builder()
                .id("user-123")
                .username("traveler")
                .phoneNumber("+123456789")
                .balance(200.0)
                .build();
        when(userService.getUserByUsername("traveler")).thenReturn(user);
        when(voucherService.findAllByUserId("user-123")).thenReturn(List.of(new VoucherDTO()));

        mockMvc.perform(get("/user/dashboard")
                        .principal(authenticatedUser())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("user/dashboard"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attributeExists("vouchers"))
                .andExpect(model().attributeExists("profileForm"));
    }

    @Test
    void updateProfile_WithValidData_UpdatesBalanceAndRedirects() throws Exception {
        UserDTO currentUser = UserDTO.builder()
                .id("user-123")
                .username("traveler")
                .phoneNumber("+123456789")
                .balance(100.0)
                .build();
        when(userService.getUserByUsername("traveler")).thenReturn(currentUser);
        when(userService.updateUser(eq("traveler"), any(UserDTO.class))).thenReturn(currentUser);

        mockMvc.perform(post("/user/dashboard/profile")
                        .principal(authenticatedUser())
                        .with(csrf())
                        .param("phoneNumber", "+380501112233")
                        .param("topUpAmount", "50.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/user/dashboard"))
                .andExpect(flash().attribute("successMessageKey", "dashboard.user.profile.updated"));

        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        verify(userService).updateUser(eq("traveler"), captor.capture());
        assertEquals("+380501112233", captor.getValue().getPhoneNumber());
        assertEquals(150.0, captor.getValue().getBalance());
    }

    @Test
    void updateProfile_WithInvalidTopUp_RendersDashboardWithErrors() throws Exception {
        UserDTO currentUser = UserDTO.builder()
                .id("user-123")
                .username("traveler")
                .phoneNumber("+123456789")
                .balance(100.0)
                .build();
        when(userService.getUserByUsername("traveler")).thenReturn(currentUser);
        when(voucherService.findAllByUserId("user-123")).thenReturn(List.of());

        mockMvc.perform(post("/user/dashboard/profile")
                        .principal(authenticatedUser())
                        .with(csrf())
                        .param("phoneNumber", "+380501112233")
                        .param("topUpAmount", "-10.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/dashboard"))
                .andExpect(model().attributeHasFieldErrors("profileForm", "topUpAmount"));
    }
}
