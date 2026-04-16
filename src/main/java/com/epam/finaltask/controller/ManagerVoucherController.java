package com.epam.finaltask.controller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.dto.voucher.VoucherCatalogFilter;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/vouchers")
public class ManagerVoucherController {
    private static final int MIN_PAGE = 0;
    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 50;

    private final VoucherService voucherService;

    @GetMapping
    public String vouchers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model
    ) {
        int safePage = Math.max(page, MIN_PAGE);
        int safeSize = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(
                safePage, safeSize,
                Sort.by(Sort.Order.desc("isHot"), Sort.Order.asc("title"))
        );
        VoucherCatalogFilter orderedOnlyFilter = VoucherCatalogFilter.builder()
                .status(VoucherStatus.REGISTERED)
                .assignedToUser(true)
                .build();
        Page<VoucherDTO> vouchersPage = voucherService.findAll(orderedOnlyFilter, pageable);

        model.addAttribute("vouchersPage", vouchersPage);
        model.addAttribute("vouchers", vouchersPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", vouchersPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);
        return "manager/vouchers";
    }

    @PostMapping("/{voucherId}/hot")
    public String setHotStatus(
            @PathVariable String voucherId,
            @RequestParam(defaultValue = "true") boolean isHot,
            RedirectAttributes redirectAttributes
    ) {
        try {
            VoucherDTO dto = new VoucherDTO();
            dto.setIsHot(isHot);
            voucherService.changeHotStatus(voucherId, dto);
            redirectAttributes.addFlashAttribute("successMessageKey", "manager.voucher.hot.updated");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "manager.voucher.hot.failed");
        }
        return "redirect:/manager/vouchers";
    }

    @PostMapping("/{voucherId}/status")
    public String changeStatus(
            @PathVariable String voucherId,
            @RequestParam VoucherStatus status,
            RedirectAttributes redirectAttributes
    ) {
        try {
            voucherService.changeStatus(voucherId, status);
            redirectAttributes.addFlashAttribute("successMessageKey", "manager.voucher.status.updated");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "manager.voucher.status.failed");
        }
        return "redirect:/manager/vouchers";
    }
}
