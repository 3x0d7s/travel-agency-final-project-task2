package com.epam.finaltask.dsl.event;

import java.math.BigDecimal;
import java.util.UUID;

public record VoucherOrderedEvent(
        String eventType,
        UUID voucherId,
        UUID userId,
        BigDecimal voucherPrice
) {
    public static VoucherOrderedEvent of(UUID voucherId, UUID userId, BigDecimal voucherPrice) {
        return new VoucherOrderedEvent("VOUCHER_ORDERED", voucherId, userId, voucherPrice);
    }
}
