package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.service.user.UserService;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final UserService userService;
    private final VoucherService voucherService;

    @GetMapping("/user/dashboard")
    public String userDashboard(Authentication authentication, Model model) {
        UserDTO user = userService.getUserByUsername(authentication.getName());
        model.addAttribute("user", user);

        if (user.getId() == null) {
            model.addAttribute("vouchers", Collections.emptyList());
        } else {
            model.addAttribute("vouchers", voucherService.findAllByUserId(user.getId()));
        }
        return "user/dashboard";
    }

    @GetMapping("/manager/dashboard")
    public String managerDashboard() {
        return "manager/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }
}
