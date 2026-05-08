package com.epam.finaltask.controller;

import com.epam.finaltask.dto.order.OrderDTO;
import com.epam.finaltask.model.OrderStatus;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.order.OrderService;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/orders")
public class ManagerOrderController {
    private final OrderService orderService;
    private final VoucherService voucherService;

    @GetMapping
    public String orders(Model model) {
        model.addAttribute("orders", orderService.findOrdersByStatus(OrderStatus.PLACED));
        return "manager/orders";
    }

    @PostMapping("/{orderId}/confirm")
    public String confirmOrder(@PathVariable UUID orderId, RedirectAttributes redirectAttributes) {
        changeOrderStatus(orderId, VoucherStatus.PAID, redirectAttributes);
        return "redirect:/manager/orders";
    }

    @PostMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable UUID orderId, RedirectAttributes redirectAttributes) {
        changeOrderStatus(orderId, VoucherStatus.CANCELED, redirectAttributes);
        return "redirect:/manager/orders";
    }

    private void changeOrderStatus(UUID orderId, VoucherStatus targetStatus, RedirectAttributes redirectAttributes) {
        try {
            OrderDTO order = orderService.findOrderById(orderId);
            voucherService.changeStatus(order.getVoucherId().toString(), targetStatus);
            redirectAttributes.addFlashAttribute("successMessageKey", "manager.order.status.updated");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessageKey", "manager.order.status.failed");
        }
    }
}
