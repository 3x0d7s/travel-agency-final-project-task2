package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UpdateUserProfileDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.service.order.OrderService;
import com.epam.finaltask.service.user.UserService;
import com.epam.finaltask.service.voucher.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final UserService userService;
    private final VoucherService voucherService;
    private final OrderService orderService;

    @GetMapping("/user/dashboard")
    public String userDashboard(Authentication authentication, Model model) {
        populateUserDashboard(authentication.getName(), model, null);
        return "user/dashboard";
    }

    @PostMapping("/user/dashboard/profile")
    public String updateProfile(
            Authentication authentication,
            @Valid @ModelAttribute("profileForm") UpdateUserProfileDTO profileForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String username = authentication.getName();
        if (bindingResult.hasErrors()) {
            populateUserDashboard(username, model, profileForm);
            return "user/dashboard";
        }

        UserDTO currentUser = userService.getUserByUsername(username);
        double currentBalance = currentUser.getBalance() == null ? 0.0 : currentUser.getBalance();

        UserDTO updateRequest = UserDTO.builder()
                .phoneNumber(profileForm.getPhoneNumber())
                .balance(currentBalance + profileForm.getTopUpAmount())
                .build();

        userService.updateUser(username, updateRequest);
        redirectAttributes.addFlashAttribute("successMessageKey", "dashboard.user.profile.updated");
        return "redirect:/user/dashboard";
    }

    @GetMapping("/manager/dashboard")
    public String managerDashboard() {
        return "manager/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    private void populateUserDashboard(String username, Model model, UpdateUserProfileDTO profileForm) {
        UserDTO user = userService.getUserByUsername(username);
        model.addAttribute("user", user);

        if (user.getId() == null) {
            model.addAttribute("vouchers", Collections.emptyList());
            model.addAttribute("orders", Collections.emptyList());
        } else {
            model.addAttribute("vouchers", voucherService.findAllByUserId(user.getId()));
            model.addAttribute("orders", orderService.findOrdersByUsername(username));
        }

        if (!model.containsAttribute("profileForm")) {
            double defaultTopUpAmount = 0.0;
            model.addAttribute(
                    "profileForm",
                    profileForm != null
                            ? profileForm
                            : new UpdateUserProfileDTO(user.getPhoneNumber(), defaultTopUpAmount)
            );
        }
    }
}
