package com.epam.finaltask.controller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.voucher.VoucherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminVoucherController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AdminVoucherControllerWebTest {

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
    void vouchersPage_ReturnsViewWithModel() throws Exception {
        VoucherDTO voucher = new VoucherDTO();
        voucher.setId(UUID.randomUUID().toString());
        voucher.setTitle("Voucher");
        when(voucherService.findAll(any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(voucher), PageRequest.of(0, 15), 1));

        mockMvc.perform(get("/admin/vouchers").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/vouchers"))
                .andExpect(model().attributeExists("vouchersPage"))
                .andExpect(model().attributeExists("vouchers"));
    }

    @Test
    void createForm_ReturnsVoucherForm() throws Exception {
        mockMvc.perform(get("/admin/vouchers/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/voucher-form"))
                .andExpect(model().attributeExists("voucher"))
                .andExpect(model().attributeExists("tourTypes"))
                .andExpect(model().attributeExists("transferTypes"))
                .andExpect(model().attributeExists("hotelTypes"))
                .andExpect(model().attributeExists("statusTypes"));
    }

    @Test
    void create_ValidPayload_RedirectsWithSuccessFlash() throws Exception {
        when(voucherService.create(any())).thenReturn(new VoucherDTO());

        mockMvc.perform(post("/admin/vouchers")
                        .with(csrf())
                        .param("title", "Summer Voucher")
                        .param("description", "desc")
                        .param("price", "300.0")
                        .param("tourType", TourType.ADVENTURE.name())
                        .param("transferType", TransferType.PLANE.name())
                        .param("hotelType", HotelType.FIVE_STARS.name())
                        .param("status", VoucherStatus.REGISTERED.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/vouchers"))
                .andExpect(flash().attribute("successMessageKey", "admin.voucher.create.success"));
    }

    @Test
    void editForm_ReturnsVoucherForm() throws Exception {
        String voucherId = UUID.randomUUID().toString();
        VoucherDTO voucher = new VoucherDTO();
        voucher.setId(voucherId);
        voucher.setTitle("Voucher");
        when(voucherService.findById(voucherId)).thenReturn(voucher);

        mockMvc.perform(get("/admin/vouchers/" + voucherId + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/voucher-form"))
                .andExpect(model().attributeExists("voucher"));
    }

    @Test
    void update_ValidPayload_RedirectsWithSuccessFlash() throws Exception {
        String voucherId = UUID.randomUUID().toString();
        when(voucherService.update(eq(voucherId), any())).thenReturn(new VoucherDTO());

        mockMvc.perform(post("/admin/vouchers/" + voucherId)
                        .with(csrf())
                        .param("title", "Summer Voucher")
                        .param("description", "desc")
                        .param("price", "300.0")
                        .param("tourType", TourType.ADVENTURE.name())
                        .param("transferType", TransferType.PLANE.name())
                        .param("hotelType", HotelType.FIVE_STARS.name())
                        .param("status", VoucherStatus.REGISTERED.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/vouchers"))
                .andExpect(flash().attribute("successMessageKey", "admin.voucher.update.success"));
    }

    @Test
    void delete_Failure_RedirectsWithErrorFlash() throws Exception {
        String voucherId = UUID.randomUUID().toString();
        doThrow(new IllegalArgumentException("cannot delete")).when(voucherService).delete(voucherId);

        mockMvc.perform(post("/admin/vouchers/" + voucherId + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/vouchers"))
                .andExpect(flash().attribute("errorMessageKey", "admin.voucher.delete.failed"));
    }
}
