package com.epam.finaltask.service;

import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.VoucherStatus;

import java.util.List;

/**
 * Backward-compatibility service alias for legacy tests/imports.
 */
public interface VoucherService {
    VoucherDTO create(VoucherDTO voucherDTO);

    VoucherDTO findById(String id);

    VoucherDTO order(String id, String userId);

    VoucherDTO pay(String id, String userId);

    VoucherDTO update(String id, VoucherDTO voucherDTO);

    void delete(String voucherId);

    VoucherDTO changeHotStatus(String id, VoucherDTO voucherDTO);

    VoucherDTO changeStatus(String id, VoucherStatus status);

    List<VoucherDTO> findAllByUserId(String userId);

    List<VoucherDTO> findAllByTourType(TourType tourType);

    List<VoucherDTO> findAllByTransferType(String transferType);

    List<VoucherDTO> findAllByPrice(Double price);

    List<VoucherDTO> findAllByHotelType(HotelType hotelType);

    /**
     * Legacy method used by older tests.
     */
    List<VoucherDTO> findAll();
}
