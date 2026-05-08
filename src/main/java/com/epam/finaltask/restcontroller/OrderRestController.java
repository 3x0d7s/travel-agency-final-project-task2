package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.api.ApiResponse;
import com.epam.finaltask.dto.order.OrderDTO;
import com.epam.finaltask.service.order.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRestController {
    private final OrderService orderService;

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getMyOrders(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new IllegalStateException("Authenticated user is required.");
        }
        List<OrderDTO> orders = orderService.findOrdersByUsername(authentication.getName());
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Orders fetched successfully", orders)
        );
    }
}
