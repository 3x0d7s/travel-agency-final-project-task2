package com.epam.finaltask.controller;

import com.epam.finaltask.model.OrderStatus;
import com.epam.finaltask.service.order.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class AdminOrderController {
    private final OrderService orderService;

    @GetMapping
    public String orders(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("selectedStatus", status);
        model.addAttribute("orderStatuses", OrderStatus.values());
        model.addAttribute(
                "orders",
                status == null ? orderService.findAllOrders() : orderService.findOrdersByStatus(status)
        );
        return "admin/orders";
    }
}
