package com.epam.finaltask.service;

import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;

import java.util.List;

/**
 * Backward-compatibility service alias for legacy tests/imports.
 */
public interface VoucherService extends com.epam.finaltask.service.voucher.VoucherService {
    List<VoucherDTO> findAllByTourType(TourType tourType);

    List<VoucherDTO> findAllByTransferType(String transferType);

    List<VoucherDTO> findAllByPrice(Double price);

    List<VoucherDTO> findAllByHotelType(HotelType hotelType);

    /**
     * Legacy method used by older tests.
     */
    List<VoucherDTO> findAll();
}
