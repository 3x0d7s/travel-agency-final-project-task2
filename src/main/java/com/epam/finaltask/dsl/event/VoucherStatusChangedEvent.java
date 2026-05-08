package com.epam.finaltask.dsl.event;

import com.epam.finaltask.model.VoucherStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record VoucherStatusChangedEvent(
        String eventType,
        UUID voucherId,
        UUID userId,
        VoucherStatus previousStatus,
        VoucherStatus newStatus,
        BigDecimal refundAmount
) {
    public static VoucherStatusChangedEvent of(
            UUID voucherId,
            UUID userId,
            VoucherStatus previousStatus,
            VoucherStatus newStatus,
            BigDecimal refundAmount
    ) {
        return new VoucherStatusChangedEvent(
                "VOUCHER_STATUS_CHANGED",
                voucherId,
                userId,
                previousStatus,
                newStatus,
                refundAmount
        );
    }
}
