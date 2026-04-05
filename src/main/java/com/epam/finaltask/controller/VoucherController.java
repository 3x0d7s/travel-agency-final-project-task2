package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.service.user.UserService;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class VoucherController {
    private final VoucherService voucherService;
    private final UserService userService;

    @GetMapping("/vouchers")
    public String catalog(
            @RequestParam(required = false) TourType tourType,
            @RequestParam(required = false) TransferType transferType,
            @RequestParam(required = false) HotelType hotelType,
            @RequestParam(required = false) Double maxPrice,
            Authentication authentication,
            Model model
    ) {
        List<VoucherDTO> vouchers = voucherService.findAll();

        if (tourType != null) {
            vouchers = vouchers.stream()
                    .filter(v -> tourType.name().equals(v.getTourType()))
                    .toList();
        }
        if (transferType != null) {
            vouchers = vouchers.stream()
                    .filter(v -> transferType.name().equals(v.getTransferType()))
                    .toList();
        }
        if (hotelType != null) {
            vouchers = vouchers.stream()
                    .filter(v -> hotelType.name().equals(v.getHotelType()))
                    .toList();
        }
        if (maxPrice != null) {
            vouchers = vouchers.stream()
                    .filter(v -> v.getPrice() != null && v.getPrice() <= maxPrice)
                    .toList();
        }

        // Keep hot vouchers at the top after filtering.
        vouchers = vouchers.stream()
                .sorted(Comparator.comparing(VoucherDTO::getIsHot, Comparator.nullsFirst(Boolean::compareTo)).reversed())
                .toList();

        model.addAttribute("vouchers", vouchers);
        model.addAttribute("tourTypes", TourType.values());
        model.addAttribute("transferTypes", TransferType.values());
        model.addAttribute("hotelTypes", HotelType.values());
        model.addAttribute("selectedTourType", tourType);
        model.addAttribute("selectedTransferType", transferType);
        model.addAttribute("selectedHotelType", hotelType);
        model.addAttribute("selectedMaxPrice", maxPrice);
        model.addAttribute("authenticated", isAuthenticatedUser(authentication));

        return "vouchers/catalog";
    }

    @PostMapping("/vouchers/{voucherId}/order")
    public String orderVoucher(
            @PathVariable String voucherId,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        if (!isAuthenticatedUser(authentication)) {
            return "redirect:/auth/sign-in";
        }

        try {
            UserDTO user = userService.getUserByUsername(authentication.getName());
            voucherService.order(voucherId, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Voucher ordered successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vouchers";
    }

    private boolean isAuthenticatedUser(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .noneMatch(authority -> "ROLE_ANONYMOUS".equals(authority.getAuthority()));
    }
}
