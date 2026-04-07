package com.epam.finaltask.service;

import java.util.List;

/**
 * Backward-compatibility service alias for legacy tests/imports.
 */
public interface VoucherService extends com.epam.finaltask.service.voucher.VoucherService {
    /**
     * Legacy method used by older tests.
     */
    List findAll();
}
