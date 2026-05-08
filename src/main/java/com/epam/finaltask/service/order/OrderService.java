package com.epam.finaltask.service.order;

import com.epam.finaltask.dto.order.OrderDTO;
import com.epam.finaltask.model.OrderStatus;
import com.epam.finaltask.model.Order;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderService {
    Order createPlacedOrder(User user, Voucher voucher, BigDecimal totalAmount);

    void syncStatusWithVoucher(Voucher voucher, VoucherStatus voucherStatus);

    void deleteByVoucherId(UUID voucherId);

    Optional<Order> findByVoucherId(UUID voucherId);

    List<OrderDTO> findOrdersByUsername(String username);

    OrderDTO findOrderById(UUID orderId);

    List<OrderDTO> findOrdersByStatus(OrderStatus status);

    List<OrderDTO> findAllOrders();
}
