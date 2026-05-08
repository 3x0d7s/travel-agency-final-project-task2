package com.epam.finaltask.dsl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RuleActions {
    public void logVoucherOrdered(String voucherId, String userId, Number voucherPrice) {
        log.info("DSL rule: voucher ordered. voucherId={}, userId={}, price={}", voucherId, userId, voucherPrice);
    }

    public void flagHighValueOrder(String voucherId, String userId, Number voucherPrice) {
        log.warn(
                "DSL rule: high value voucher order. voucherId={}, userId={}, price={}",
                voucherId,
                userId,
                voucherPrice
        );
    }

    public void logVoucherStatusChanged(String voucherId, String previousStatus, String newStatus) {
        log.info(
                "DSL rule: voucher status changed. voucherId={}, previousStatus={}, newStatus={}",
                voucherId,
                previousStatus,
                newStatus
        );
    }

    public void logRefundIssued(String voucherId, String userId, Number refundAmount) {
        log.info(
                "DSL rule: refund issued for canceled voucher. voucherId={}, userId={}, refund={}",
                voucherId,
                userId,
                refundAmount
        );
    }

    public void logUserAccountStatusChanged(String userId, Boolean previousActive, Boolean newActive) {
        log.info(
                "DSL rule: user account status changed. userId={}, previousActive={}, newActive={}",
                userId,
                previousActive,
                newActive
        );
    }
}
