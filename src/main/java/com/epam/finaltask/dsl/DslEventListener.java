package com.epam.finaltask.dsl;

import com.epam.finaltask.dsl.event.UserAccountStatusChangedEvent;
import com.epam.finaltask.dsl.event.VoucherOrderedEvent;
import com.epam.finaltask.dsl.event.VoucherStatusChangedEvent;
import dev.kyut.dsl.core.RuleContext;
import dev.kyut.dsl.engine.RuleEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class DslEventListener {
    private final RuleEngine ruleEngine;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleVoucherOrdered(VoucherOrderedEvent event) {
        boolean highValueOrder = event.voucherPrice() != null
                && event.voucherPrice().compareTo(java.math.BigDecimal.valueOf(1500)) >= 0;
        RuleContext context = baseEventContext(event.eventType())
                .put("voucherId", toStringValue(event.voucherId()))
                .put("userId", toStringValue(event.userId()))
                .put("voucherPrice", event.voucherPrice())
                .put("highValueOrder", highValueOrder);
        executeAndLog(event.eventType(), context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleVoucherStatusChanged(VoucherStatusChangedEvent event) {
        boolean canceledWithRefund = "CANCELED".equals(enumName(event.newStatus()))
                && event.refundAmount() != null
                && event.refundAmount().compareTo(java.math.BigDecimal.ZERO) > 0;
        RuleContext context = baseEventContext(event.eventType())
                .put("voucherId", toStringValue(event.voucherId()))
                .put("userId", toStringValue(event.userId()))
                .put("previousStatus", enumName(event.previousStatus()))
                .put("newStatus", enumName(event.newStatus()))
                .put("refundAmount", event.refundAmount())
                .put("canceledWithRefund", canceledWithRefund);
        executeAndLog(event.eventType(), context);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserAccountStatusChanged(UserAccountStatusChangedEvent event) {
        RuleContext context = baseEventContext(event.eventType())
                .put("userId", toStringValue(event.userId()))
                .put("previousActive", event.previousActive())
                .put("newActive", event.newActive());
        executeAndLog(event.eventType(), context);
    }

    private void executeAndLog(String eventType, RuleContext context) {
        var report = ruleEngine.execute(context);
        log.debug("Travel DSL processed eventType={}, matchedRules={}", eventType, report.matchedRules());
    }

    private RuleContext baseEventContext(String eventType) {
        return new RuleContext().put("eventType", eventType);
    }

    private String toStringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private String enumName(Enum<?> value) {
        return value == null ? null : value.name();
    }
}
