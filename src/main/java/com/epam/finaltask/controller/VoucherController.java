package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.InsufficientBalanceException;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.service.user.UserService;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class VoucherController {
    private static final int MIN_PAGE = 0;
    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 50;

    private final VoucherService voucherService;
    private final UserService userService;

    @GetMapping("/vouchers")
    public String catalog(
            @RequestParam(required = false) TourType tourType,
            @RequestParam(required = false) TransferType transferType,
            @RequestParam(required = false) HotelType hotelType,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication,
            Model model
    ) {
        int safePage = Math.max(page, MIN_PAGE);
        int safeSize = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);

        // Hot vouchers always appear first, then by id for stable ordering.
        Pageable pageable = PageRequest.of(
                safePage, safeSize,
                Sort.by(Sort.Order.desc("isHot"), Sort.Order.asc("title"))
        );

        if (authentication != null) {
            UserDTO user = userService.getUserByUsername(authentication.getName());
            model.addAttribute("user", user);
        }

        Page<VoucherDTO> vouchersPage = voucherService.findAll(tourType, transferType, hotelType, maxPrice, pageable);

        model.addAttribute("vouchersPage", vouchersPage);
        model.addAttribute("vouchers", vouchersPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", vouchersPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);

        model.addAttribute("tourTypes", TourType.values());
        model.addAttribute("transferTypes", TransferType.values());
        model.addAttribute("hotelTypes", HotelType.values());

        model.addAttribute("selectedTourType", tourType);
        model.addAttribute("selectedTransferType", transferType);
        model.addAttribute("selectedHotelType", hotelType);
        model.addAttribute("selectedMaxPrice", maxPrice);
        model.addAttribute("authenticated", isAuthenticatedUser(authentication));
        if (isAuthenticatedUser(authentication)) {
            UserDTO currentUser = userService.getUserByUsername(authentication.getName());
            model.addAttribute("currentUserId", currentUser.getId());
        }

        return "vouchers/catalog";
    }

    @PostMapping("/vouchers/{voucherId}/order")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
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
            redirectAttributes.addFlashAttribute("successMessageKey", "voucher.order.success");
        } catch (InsufficientBalanceException ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "voucher.order.insufficientBalance");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "voucher.order.failed");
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
