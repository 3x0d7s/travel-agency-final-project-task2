package com.epam.finaltask.service.order;

import com.epam.finaltask.model.Order;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface OrderService {
    Order createPlacedOrder(User user, Voucher voucher, BigDecimal totalAmount);

    void syncStatusWithVoucher(Voucher voucher, VoucherStatus voucherStatus);

    void deleteByVoucherId(UUID voucherId);

    Optional<Order> findByVoucherId(UUID voucherId);
}
