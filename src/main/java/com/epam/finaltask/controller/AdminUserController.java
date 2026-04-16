package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UpdateUserRoleDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.service.user.UserService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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
            Authentication authentication,
            Model model) {
        int safePage = Math.max(page, MIN_PAGE);
        int safeSize = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Order.asc("username")));
        Page<UserDTO> usersPage = userService.findAll(pageable);
        Map<String, Boolean> userCanBeBlockedById = usersPage.getContent()
                .stream()
                .collect(Collectors.toMap(
                        UserDTO::getId,
                        user -> !userService.hasPendingVouchers(UUID.fromString(user.getId())),
                        (left, right) -> left
                ));

        model.addAttribute("usersPage", usersPage);
        model.addAttribute("users", usersPage.getContent());
        model.addAttribute("roles", Role.values());
        model.addAttribute("userCanBeBlockedById", userCanBeBlockedById);
        model.addAttribute("currentAdminUsername", currentUsername(authentication));
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", usersPage.getTotalPages());
        model.addAttribute("pageSize", safeSize);
        return "admin/users";
    }

    @PostMapping("/{userId}/status")
    public String changeUserStatus(
            @PathVariable String userId,
            @RequestParam boolean active,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            UserDTO current = userService.getUserById(UUID.fromString(userId));
            if (isSelfAction(authentication, current) && !active) {
                redirectAttributes.addFlashAttribute("errorMessageKey", "admin.user.status.selfBlockDenied");
                return "redirect:/admin/users";
            }
            current.setActive(active);
            userService.changeAccountStatus(current);
            redirectAttributes.addFlashAttribute("successMessageKey", "admin.user.status.updated");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "admin.user.status.blockedByPending");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "admin.user.status.failed");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{userId}/role")
    public String changeUserRole(
            @PathVariable String userId,
            @RequestParam Role role,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            UserDTO current = userService.getUserById(UUID.fromString(userId));
            if (isSelfAction(authentication, current) && !role.name().equals(current.getRole())) {
                redirectAttributes.addFlashAttribute("errorMessageKey", "admin.user.role.selfChangeDenied");
                return "redirect:/admin/users";
            }
            userService.changeAccountRole(
                    UpdateUserRoleDTO.builder()
                            .id(userId)
                            .role(role)
                            .build()
            );
            redirectAttributes.addFlashAttribute("successMessageKey", "admin.user.role.updated");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "admin.user.role.failed");
        }
        return "redirect:/admin/users";
    }

    private boolean isSelfAction(Authentication authentication, UserDTO targetUser) {
        return targetUser != null && targetUser.getUsername() != null
                && targetUser.getUsername().equals(currentUsername(authentication));
    }

    private String currentUsername(Authentication authentication) {
        return authentication == null ? null : authentication.getName();
    }
}
