package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.InsufficientBalanceException;
import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.user.UserService;
import com.epam.finaltask.service.voucher.VoucherService;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VoucherController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class VoucherControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoucherService voucherService;

    @MockBean
    private UserService userService;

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
    void orderVoucher_AuthenticatedUser_RedirectsWithSuccessMessage() throws Exception {
        UserDTO user = UserDTO.builder().id("user-123").username("traveler").build();
        when(userService.getUserByUsername("traveler")).thenReturn(user);

        mockMvc.perform(post("/vouchers/voucher-1/order")
                        .principal(authenticatedUser())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vouchers"))
                .andExpect(flash().attribute("successMessageKey", "voucher.order.success"));
    }

    @Test
    void payVoucher_AuthenticatedUser_RedirectsWithSuccessMessage() throws Exception {
        UserDTO user = UserDTO.builder().id("user-123").username("traveler").build();
        when(userService.getUserByUsername("traveler")).thenReturn(user);

        mockMvc.perform(post("/vouchers/voucher-1/pay")
                        .principal(authenticatedUser())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/dashboard"))
                .andExpect(flash().attribute("successMessageKey", "voucher.pay.success"));
    }

    @Test
    void payVoucher_WithInsufficientBalance_RedirectsWithErrorMessage() throws Exception {
        UserDTO user = UserDTO.builder().id("user-123").username("traveler").build();
        when(userService.getUserByUsername("traveler")).thenReturn(user);
        doThrow(new InsufficientBalanceException("Not enough money"))
                .when(voucherService).pay(eq("voucher-1"), eq("user-123"));

        mockMvc.perform(post("/vouchers/voucher-1/pay")
                        .principal(authenticatedUser())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/dashboard"))
                .andExpect(flash().attribute("errorMessageKey", "voucher.pay.insufficientBalance"));
    }
}
