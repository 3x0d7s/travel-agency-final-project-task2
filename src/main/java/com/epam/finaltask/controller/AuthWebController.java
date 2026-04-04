package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.service.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthWebController {
    private final UserService userService;

    @GetMapping("/sign-in")
    public String signIn(
            Authentication authentication,
            Model model
    ) {
        if (isAuthenticatedUser(authentication)) {
            return "redirect:" + resolveDashboard(authentication);
        }

        if (!model.containsAttribute("registeredMessage")) {
            model.addAttribute("registeredMessage", null);
        }
        return "auth/sign-in";
    }

    @GetMapping("/sign-up")
    public String signUp(Authentication authentication, Model model) {
        if (isAuthenticatedUser(authentication)) {
            return "redirect:" + resolveDashboard(authentication);
        }

        if (!model.containsAttribute("createUser")) {
            model.addAttribute("createUser", new CreateUserDTO());
        }
        return "auth/sign-up";
    }

    @PostMapping("/sign-up")
    public String register(
            @Valid @ModelAttribute("createUser") CreateUserDTO createUserDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/sign-up";
        }

        try {
            userService.register(createUserDTO);
        } catch (CreateUserException ex) {
            bindingResult.reject("registration.failed", ex.getMessage());
            return "auth/sign-up";
        }

        redirectAttributes.addFlashAttribute(
                "registeredMessage",
                "Account created successfully. Please sign in."
        );
        return "redirect:/auth/sign-in?registered";
    }

    private String resolveDashboard(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (isAdmin) {
            return "/admin/dashboard";
        }

        boolean isManager = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
        if (isManager) {
            return "/manager/dashboard";
        }

        return "/user/dashboard";
    }

    private boolean isAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .noneMatch("ROLE_ANONYMOUS"::equals);
    }
}
