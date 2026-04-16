package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.dto.voucher.VoucherCatalogFilter;
import com.epam.finaltask.exception.InsufficientBalanceException;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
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

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class VoucherController {
    private static final int MIN_PAGE = 0;
    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 50;
    private static final String SORT_DEFAULT = "hot_desc_title_asc";

    private final VoucherService voucherService;
    private final UserService userService;

    @GetMapping("/vouchers")
    public String catalog(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) TourType tourType,
            @RequestParam(required = false) TransferType transferType,
            @RequestParam(required = false) HotelType hotelType,
            @RequestParam(required = false) VoucherStatus status,
            @RequestParam(required = false) Boolean hot,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) LocalDate arrivalDateFrom,
            @RequestParam(required = false) LocalDate arrivalDateTo,
            @RequestParam(required = false) LocalDate evictionDateFrom,
            @RequestParam(required = false) LocalDate evictionDateTo,
            @RequestParam(defaultValue = SORT_DEFAULT) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication,
            Model model
    ) {
        int safePage = Math.max(page, MIN_PAGE);
        int safeSize = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);
        Sort sortOrder = resolveSort(sort);
        String appliedSort = resolveSortCode(sort);

        Double safeMinPrice = normalizeMinPrice(minPrice, maxPrice);
        Double safeMaxPrice = normalizeMaxPrice(minPrice, maxPrice);
        LocalDate safeArrivalDateFrom = normalizeStartDate(arrivalDateFrom, arrivalDateTo);
        LocalDate safeArrivalDateTo = normalizeEndDate(arrivalDateFrom, arrivalDateTo);
        LocalDate safeEvictionDateFrom = normalizeStartDate(evictionDateFrom, evictionDateTo);
        LocalDate safeEvictionDateTo = normalizeEndDate(evictionDateFrom, evictionDateTo);
        String normalizedKeyword = normalizeKeyword(keyword);

        Pageable pageable = PageRequest.of(safePage, safeSize, sortOrder);

        VoucherCatalogFilter filter = VoucherCatalogFilter.builder()
                .keyword(normalizedKeyword)
                .tourType(tourType)
                .transferType(transferType)
                .hotelType(hotelType)
                .status(status)
                .hot(hot)
                .minPrice(safeMinPrice)
                .maxPrice(safeMaxPrice)
                .arrivalDateFrom(safeArrivalDateFrom)
                .arrivalDateTo(safeArrivalDateTo)
                .evictionDateFrom(safeEvictionDateFrom)
                .evictionDateTo(safeEvictionDateTo)
                .build();

        if (authentication != null) {
            UserDTO user = userService.getUserByUsername(authentication.getName());
            model.addAttribute("user", user);
        }

        Page<VoucherDTO> vouchersPage = voucherService.findAll(filter, pageable);

        model.addAttribute("vouchersPage", vouchersPage);
        model.addAttribute("vouchers", vouchersPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", vouchersPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);

        model.addAttribute("tourTypes", TourType.values());
        model.addAttribute("transferTypes", TransferType.values());
        model.addAttribute("hotelTypes", HotelType.values());
        model.addAttribute("statusTypes", VoucherStatus.values());

        model.addAttribute("selectedKeyword", normalizedKeyword);
        model.addAttribute("selectedTourType", tourType);
        model.addAttribute("selectedTransferType", transferType);
        model.addAttribute("selectedHotelType", hotelType);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedHot", hot);
        model.addAttribute("selectedMinPrice", safeMinPrice);
        model.addAttribute("selectedMaxPrice", safeMaxPrice);
        model.addAttribute("selectedArrivalDateFrom", safeArrivalDateFrom);
        model.addAttribute("selectedArrivalDateTo", safeArrivalDateTo);
        model.addAttribute("selectedEvictionDateFrom", safeEvictionDateFrom);
        model.addAttribute("selectedEvictionDateTo", safeEvictionDateTo);
        model.addAttribute("selectedSort", appliedSort);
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

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }

    private Double normalizeMinPrice(Double minPrice, Double maxPrice) {
        if (minPrice == null || maxPrice == null) {
            return minPrice;
        }
        return Math.min(minPrice, maxPrice);
    }

    private Double normalizeMaxPrice(Double minPrice, Double maxPrice) {
        if (minPrice == null || maxPrice == null) {
            return maxPrice;
        }
        return Math.max(minPrice, maxPrice);
    }

    private LocalDate normalizeStartDate(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return from;
        }
        return from.isAfter(to) ? to : from;
    }

    private LocalDate normalizeEndDate(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return to;
        }
        return from.isAfter(to) ? from : to;
    }

    private String resolveSortCode(String sortCode) {
        if (sortCode == null || sortCode.isBlank()) {
            return SORT_DEFAULT;
        }
        return switch (sortCode) {
            case "price_asc", "price_desc", "arrival_asc", "arrival_desc", "title_asc", "title_desc", "status_asc" -> sortCode;
            default -> SORT_DEFAULT;
        };
    }

    private Sort resolveSort(String sortCode) {
        return switch (resolveSortCode(sortCode)) {
            case "price_asc" -> Sort.by(Sort.Order.asc("price"), Sort.Order.asc("title"));
            case "price_desc" -> Sort.by(Sort.Order.desc("price"), Sort.Order.asc("title"));
            case "arrival_asc" -> Sort.by(Sort.Order.asc("arrivalDate"), Sort.Order.asc("title"));
            case "arrival_desc" -> Sort.by(Sort.Order.desc("arrivalDate"), Sort.Order.asc("title"));
            case "title_desc" -> Sort.by(Sort.Order.desc("title"));
            case "status_asc" -> Sort.by(Sort.Order.asc("status"), Sort.Order.asc("title"));
            case "title_asc" -> Sort.by(Sort.Order.asc("title"));
            default -> Sort.by(Sort.Order.desc("isHot"), Sort.Order.asc("title"));
        };
    }

    private boolean isAuthenticatedUser(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .noneMatch(authority -> "ROLE_ANONYMOUS".equals(authority.getAuthority()));
    }
}
