package com.epam.finaltask.controller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.voucher.VoucherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;

@WebMvcTest(ManagerVoucherController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ManagerVoucherControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoucherService voucherService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtTokenService jwtTokenService;

    @MockBean
    private AuthenticationProvider authenticationProvider;

    @Test
    void vouchersPage_RegisteredVoucher_RendersPaidAndCanceledActions() throws Exception {
        VoucherDTO voucher = new VoucherDTO();
        voucher.setId("voucher-1");
        voucher.setTitle("Test voucher");
        voucher.setStatus(VoucherStatus.REGISTERED.name());

        Page<VoucherDTO> page = new PageImpl<>(List.of(voucher), PageRequest.of(0, 15), 1);
        when(voucherService.findAll(isNull(), isNull(), isNull(), isNull(), any())).thenReturn(page);

        mockMvc.perform(get("/manager/vouchers").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("manager/vouchers"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"status\" value=\"PAID\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"status\" value=\"CANCELED\"")));
    }

    @Test
    void setHotStatus_RedirectsToManagerVouchers() throws Exception {
        mockMvc.perform(post("/manager/vouchers/voucher-1/hot")
                        .with(csrf())
                        .param("isHot", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manager/vouchers"));
    }

    @Test
    void changeStatus_Success_RedirectsWithSuccessFlash() throws Exception {
        mockMvc.perform(post("/manager/vouchers/voucher-1/status")
                        .with(csrf())
                        .param("status", VoucherStatus.PAID.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manager/vouchers"))
                .andExpect(flash().attribute("successMessageKey", "manager.voucher.status.updated"));
    }

    @Test
    void changeStatus_Failure_RedirectsWithErrorFlash() throws Exception {
        doThrow(new IllegalArgumentException("bad status"))
                .when(voucherService).changeStatus("voucher-1", VoucherStatus.CANCELED);

        mockMvc.perform(post("/manager/vouchers/voucher-1/status")
                        .with(csrf())
                        .param("status", VoucherStatus.CANCELED.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manager/vouchers"))
                .andExpect(flash().attribute("errorMessageKey", "manager.voucher.status.failed"));
    }
}
