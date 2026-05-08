package com.epam.finaltask.dsl.event;

import java.util.UUID;

public record UserAccountStatusChangedEvent(
        String eventType,
        UUID userId,
        boolean previousActive,
        boolean newActive
) {
    public static UserAccountStatusChangedEvent of(UUID userId, boolean previousActive, boolean newActive) {
        return new UserAccountStatusChangedEvent("USER_ACCOUNT_STATUS_CHANGED", userId, previousActive, newActive);
    }
}
