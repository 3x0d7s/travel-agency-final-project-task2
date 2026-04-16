package com.epam.finaltask.controller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.dto.voucher.VoucherCatalogFilter;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.voucher.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/vouchers")
public class AdminVoucherController {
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
        Page<VoucherDTO> vouchersPage = voucherService.findAll(VoucherCatalogFilter.empty(), pageable);

        model.addAttribute("vouchersPage", vouchersPage);
        model.addAttribute("vouchers", vouchersPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", vouchersPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);
        return "admin/vouchers";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("voucher", new VoucherDTO());
        populateEnums(model);
        model.addAttribute("formAction", "/admin/vouchers");
        model.addAttribute("formTitleKey", "admin.voucherForm.create.title");
        return "admin/voucher-form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("voucher") VoucherDTO voucherDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateEnums(model);
            model.addAttribute("formAction", "/admin/vouchers");
            model.addAttribute("formTitleKey", "admin.voucherForm.create.title");
            return "admin/voucher-form";
        }

        try {
            voucherService.create(voucherDTO);
            redirectAttributes.addFlashAttribute("successMessageKey", "admin.voucher.create.success");
            return "redirect:/admin/vouchers";
        } catch (Exception ex) {
            bindingResult.reject("voucher.create.failed", ex.getMessage());
            populateEnums(model);
            model.addAttribute("formAction", "/admin/vouchers");
            model.addAttribute("formTitleKey", "admin.voucherForm.create.title");
            return "admin/voucher-form";
        }
    }

    @GetMapping("/{voucherId}/edit")
    public String editForm(@PathVariable String voucherId, Model model) {
        VoucherDTO voucher = voucherService.findById(voucherId);
        model.addAttribute("voucher", voucher);
        populateEnums(model);
        model.addAttribute("formAction", "/admin/vouchers/" + voucherId);
        model.addAttribute("formTitleKey", "admin.voucherForm.edit.title");
        return "admin/voucher-form";
    }

    @PostMapping("/{voucherId}")
    public String update(
            @PathVariable String voucherId,
            @Valid @ModelAttribute("voucher") VoucherDTO voucherDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateEnums(model);
            model.addAttribute("formAction", "/admin/vouchers/" + voucherId);
            model.addAttribute("formTitleKey", "admin.voucherForm.edit.title");
            return "admin/voucher-form";
        }

        try {
            voucherService.update(voucherId, voucherDTO);
            redirectAttributes.addFlashAttribute("successMessageKey", "admin.voucher.update.success");
        } catch (Exception ex) {
            bindingResult.reject("voucher.update.failed", ex.getMessage());
            populateEnums(model);
            model.addAttribute("formAction", "/admin/vouchers/" + voucherId);
            model.addAttribute("formTitleKey", "admin.voucherForm.edit.title");
            return "admin/voucher-form";
        }
        return "redirect:/admin/vouchers";
    }

    @PostMapping("/{voucherId}/delete")
    public String delete(
            @PathVariable String voucherId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            voucherService.delete(voucherId);
            redirectAttributes.addFlashAttribute("successMessageKey", "admin.voucher.delete.success");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "admin.voucher.delete.failed");
        }
        return "redirect:/admin/vouchers";
    }

    private void populateEnums(Model model) {
        model.addAttribute("tourTypes", TourType.values());
        model.addAttribute("transferTypes", TransferType.values());
        model.addAttribute("hotelTypes", HotelType.values());
        model.addAttribute("statusTypes", VoucherStatus.values());
    }
}
