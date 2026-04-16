package com.epam.finaltask.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;

public interface VoucherRepository extends JpaRepository<Voucher, UUID>, JpaSpecificationExecutor<Voucher> {
    List<Voucher> findAllByUserId(UUID userId);

    Page<Voucher> findAllByUserId(UUID userId, Pageable pageable);

    boolean existsByUserIdAndStatus(UUID userId, VoucherStatus status);
}
