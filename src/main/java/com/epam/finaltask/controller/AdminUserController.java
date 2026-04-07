package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.service.user.UserService;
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

import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserController {
    private static final int MIN_PAGE = 0;
    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 50;

    private final UserService userService;

    @GetMapping
    public String users(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model
    ) {
        int safePage = Math.max(page, MIN_PAGE);
        int safeSize = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Order.asc("username")));
        Page<UserDTO> usersPage = userService.findAll(pageable);

        model.addAttribute("usersPage", usersPage);
        model.addAttribute("users", usersPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", usersPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);
        return "admin/users";
    }

    @PostMapping("/{userId}/status")
    public String changeUserStatus(
            @PathVariable String userId,
            @RequestParam boolean active,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserDTO current = userService.getUserById(UUID.fromString(userId));
            current.setActive(active);
            userService.changeAccountStatus(current);
            redirectAttributes.addFlashAttribute("successMessageKey", "admin.user.status.updated");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "admin.user.status.failed");
        }
        return "redirect:/admin/users";
    }
}
