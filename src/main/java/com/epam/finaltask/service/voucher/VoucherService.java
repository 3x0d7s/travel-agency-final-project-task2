package com.epam.finaltask.service.voucher;

import java.util.List;

import com.epam.finaltask.dto.voucher.VoucherCatalogFilter;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.model.VoucherStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VoucherService {
    VoucherDTO create(VoucherDTO voucherDTO);
    VoucherDTO findById(String id);
    VoucherDTO order(String id, String userId);
    VoucherDTO update(String id, VoucherDTO voucherDTO);
    void delete(String voucherId);
    VoucherDTO changeHotStatus(String id, VoucherDTO voucherDTO);
    VoucherDTO changeStatus(String id, VoucherStatus status);

    List<VoucherDTO> findAllByUserId(String userId);

    Page<VoucherDTO> findAll(VoucherCatalogFilter filter, Pageable pageable);
}
