package com.epam.finaltask.service.order;

import com.epam.finaltask.dto.order.OrderDTO;
import com.epam.finaltask.mapper.OrderMapper;
import com.epam.finaltask.model.Order;
import com.epam.finaltask.model.OrderStatus;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.repository.OrderRepository;
import com.epam.finaltask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public Order createPlacedOrder(User user, Voucher voucher, BigDecimal totalAmount) {
        if (orderRepository.findByVoucherId(voucher.getId()).isPresent()) {
            throw new IllegalStateException("Order already exists for this voucher.");
        }

        Order order = new Order();
        order.setUser(user);
        order.setVoucher(voucher);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PLACED);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public void syncStatusWithVoucher(Voucher voucher, VoucherStatus voucherStatus) {
        Order order = orderRepository.findByVoucherId(voucher.getId()).orElse(null);
        if (order == null) {
            return;
        }

        if (voucherStatus == VoucherStatus.PAID) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else if (voucherStatus == VoucherStatus.CANCELED) {
            order.setStatus(OrderStatus.CANCELED);
        } else if (voucherStatus == VoucherStatus.REGISTERED) {
            order.setStatus(OrderStatus.PLACED);
        }
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void deleteByVoucherId(UUID voucherId) {
        orderRepository.deleteByVoucherId(voucherId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findByVoucherId(UUID voucherId) {
        return orderRepository.findByVoucherId(voucherId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> findOrdersByUsername(String username) {
        User user = userRepository.findUserByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found by username: " + username));
        return orderRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO findOrderById(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found by id: " + orderId));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> findOrdersByStatus(OrderStatus status) {
        return orderRepository.findAllByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> findAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }
}
