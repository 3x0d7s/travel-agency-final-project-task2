package com.epam.finaltask.controller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/vouchers")
public class ManagerVoucherController {
    private final VoucherService voucherService;

    @GetMapping
    public String vouchers(Model model) {
        model.addAttribute("vouchers", voucherService.findAll());
        model.addAttribute("statusOptions", VoucherStatus.values());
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
            redirectAttributes.addFlashAttribute("successMessage", "Hot status updated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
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
            Optional<VoucherDTO> currentVoucher = voucherService.findAll().stream()
                    .filter(voucher -> voucherId.equals(voucher.getId()))
                    .findFirst();

            if (currentVoucher.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Voucher not found.");
                return "redirect:/manager/vouchers";
            }

            VoucherStatus currentStatus = VoucherStatus.valueOf(currentVoucher.get().getStatus());
            boolean validTransition = currentStatus == VoucherStatus.REGISTERED
                    && (status == VoucherStatus.PAID || status == VoucherStatus.CANCELED);
            if (!validTransition && status != currentStatus) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Invalid transition. Manager can only change REGISTERED to PAID or CANCELED."
                );
                return "redirect:/manager/vouchers";
            }

            VoucherDTO dto = new VoucherDTO();
            dto.setStatus(status.name());
            voucherService.update(voucherId, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Voucher status updated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/manager/vouchers";
    }
}
