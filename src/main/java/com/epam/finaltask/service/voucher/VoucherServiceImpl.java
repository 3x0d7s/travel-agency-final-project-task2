package com.epam.finaltask.service.voucher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epam.finaltask.dto.voucher.VoucherCatalogFilter;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.dsl.event.VoucherOrderedEvent;
import com.epam.finaltask.dsl.event.VoucherStatusChangedEvent;
import com.epam.finaltask.exception.InsufficientBalanceException;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import com.epam.finaltask.repository.VoucherSpecification;
import com.epam.finaltask.service.order.OrderService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {
    private final VoucherRepository voucherRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final VoucherMapper voucherMapper;
    private final ApplicationEventPublisher eventPublisher;

    private Voucher findVoucher(String voucherId) {
        return voucherRepository.findById(UUID.fromString(voucherId))
                .orElseThrow(() -> new IllegalArgumentException("Voucher not found by id: " + voucherId));
    }

    @Override
    public VoucherDTO findById(String id) {
        return voucherMapper.toVoucherDTO(findVoucher(id));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found by id: " + userId));
    }

    private void ensureActiveUser(User user) {
        if (!user.isActive()) {
            throw new IllegalStateException("Blocked user cannot perform voucher actions.");
        }
    }

    private void ensureRegisteredVoucher(Voucher voucher) {
        if (voucher.getStatus() != null && voucher.getStatus() != VoucherStatus.REGISTERED) {
            throw new IllegalStateException("Only REGISTERED vouchers can be processed.");
        }
    }

    private void ensureOrderedVoucher(Voucher voucher) {
        if (voucher.getUser() == null) {
            throw new IllegalStateException("Only ordered vouchers can be processed.");
        }
    }

    private void validateDates(Voucher voucher, boolean isCreateOperation) {
        LocalDate today = LocalDate.now();
        if (isCreateOperation && voucher.getArrivalDate() == null) {
            throw new IllegalArgumentException("Arrival date is required for new vouchers.");
        }
        if (isCreateOperation && voucher.getEvictionDate() == null) {
            throw new IllegalArgumentException("Eviction date is required for new vouchers.");
        }
        if (isCreateOperation
                && voucher.getArrivalDate() != null
                && voucher.getArrivalDate().isBefore(today)) {
            throw new IllegalArgumentException("Arrival date cannot be in the past.");
        }
        if (isCreateOperation
                && voucher.getEvictionDate() != null
                && voucher.getEvictionDate().isBefore(today)) {
            throw new IllegalArgumentException("Eviction date cannot be in the past.");
        }
        if (voucher.getArrivalDate() != null
                && voucher.getEvictionDate() != null
                && voucher.getEvictionDate().isBefore(voucher.getArrivalDate())) {
            throw new IllegalArgumentException("Eviction date cannot be before arrival date.");
        }
    }

    private void validateVoucherFields(Voucher voucher, boolean isCreateOperation) {
        if (voucher == null) {
            throw new IllegalArgumentException("Voucher payload cannot be null.");
        }
        if (voucher.getTitle() == null || voucher.getTitle().isBlank()) {
            throw new IllegalArgumentException("Voucher title cannot be empty.");
        }
        if (voucher.getTitle().length() > 255) {
            throw new IllegalArgumentException("Voucher title must be up to 255 characters.");
        }
        if (voucher.getDescription() != null && voucher.getDescription().length() > 1000) {
            throw new IllegalArgumentException("Voucher description must be up to 1000 characters.");
        }
        if (voucher.getPrice() == null || voucher.getPrice() < 0) {
            throw new IllegalArgumentException("Voucher price must be non-negative.");
        }
        if (voucher.getTourType() == null || voucher.getTransferType() == null || voucher.getHotelType() == null) {
            throw new IllegalArgumentException("Voucher type, transfer type, and hotel type are required.");
        }
        if (voucher.getStatus() == null) {
            throw new IllegalArgumentException("Voucher status is required.");
        }
        validateDates(voucher, isCreateOperation);
    }

    @Transactional
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public VoucherDTO create(VoucherDTO voucherDTO) {
        if (voucherDTO == null) {
            throw new IllegalArgumentException("Voucher payload cannot be null.");
        }
        Voucher voucher = voucherMapper.toVoucher(voucherDTO);
        if (voucher.getStatus() == null) {
            voucher.setStatus(VoucherStatus.REGISTERED);
        }
        if (voucherDTO.getIsHot() == null) {
            voucher.setHot(false);
        }
        validateVoucherFields(voucher, true);
        if (voucherDTO.getUserId() != null) {
            User user = findUser(voucherDTO.getUserId());
            voucher.setUser(user);
        }

        Voucher savedVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Transactional
    @Override
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public VoucherDTO order(String id, String userId) {
        Voucher voucher = findVoucher(id);
        User user = findUser(UUID.fromString(userId));

        ensureActiveUser(user);
        if (voucher.getUser() != null) {
            throw new IllegalStateException("Voucher is already ordered by another user.");
        }
        if (orderService != null && orderService.findByVoucherId(voucher.getId()).isPresent()) {
            throw new IllegalStateException("Order already exists for this voucher.");
        }
        ensureRegisteredVoucher(voucher);

        BigDecimal currentBalance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        BigDecimal voucherPrice = BigDecimal.valueOf(voucher.getPrice());
        if (currentBalance.compareTo(voucherPrice) < 0) {
            throw new InsufficientBalanceException("Insufficient balance to order this voucher.");
        }

        user.setBalance(currentBalance.subtract(voucherPrice));
        voucher.setUser(user);

        userRepository.save(user);
        Voucher savedVoucher = voucherRepository.save(voucher);
        if (orderService != null) {
            orderService.createPlacedOrder(user, savedVoucher, voucherPrice);
        }
        if (eventPublisher != null) {
            eventPublisher.publishEvent(VoucherOrderedEvent.of(savedVoucher.getId(), user.getId(), voucherPrice));
        }
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Transactional
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public VoucherDTO update(String id, VoucherDTO voucherDTO) {
        if (voucherDTO == null) {
            throw new IllegalArgumentException("Voucher payload cannot be null.");
        }
        Voucher existing = findVoucher(id);
        Voucher updates = voucherMapper.toVoucher(voucherDTO);
        VoucherStatus previousStatus = existing.getStatus();

        updateVoucher(voucherDTO, updates, existing);
        handleAdminReopenTransition(existing, updates, previousStatus);

        validateVoucherFields(existing, false);
        Voucher savedVoucher = voucherRepository.save(existing);
        if (orderService != null && savedVoucher.getUser() != null && orderService.findByVoucherId(savedVoucher.getId()).isEmpty()) {
            orderService.createPlacedOrder(
                    savedVoucher.getUser(),
                    savedVoucher,
                    BigDecimal.valueOf(savedVoucher.getPrice())
            );
        }
        if (orderService != null) {
            orderService.syncStatusWithVoucher(savedVoucher, savedVoucher.getStatus());
        }
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    private void handleAdminReopenTransition(
            Voucher existing,
            Voucher updates,
            VoucherStatus previousStatus
    ) {
        boolean reopenRequested = previousStatus == VoucherStatus.CANCELED
                && updates.getStatus() == VoucherStatus.REGISTERED;
        if (!reopenRequested) {
            return;
        }

        existing.setUser(null);
        if (orderService != null) {
            orderService.deleteByVoucherId(existing.getId());
        }
    }

    private void updateVoucher(VoucherDTO voucherDTO, Voucher updates, Voucher existing) {
        if (updates.getTitle() != null) {
            existing.setTitle(updates.getTitle());
        }
        if (updates.getDescription() != null) {
            existing.setDescription(updates.getDescription());
        }
        if (updates.getPrice() != null) {
            existing.setPrice(updates.getPrice());
        }
        if (updates.getTourType() != null) {
            existing.setTourType(updates.getTourType());
        }
        if (updates.getTransferType() != null) {
            existing.setTransferType(updates.getTransferType());
        }
        if (updates.getHotelType() != null) {
            existing.setHotelType(updates.getHotelType());
        }
        if (updates.getStatus() != null) {
            existing.setStatus(updates.getStatus());
        }
        if (updates.getArrivalDate() != null) {
            existing.setArrivalDate(updates.getArrivalDate());
        }
        if (updates.getEvictionDate() != null) {
            existing.setEvictionDate(updates.getEvictionDate());
        }
        if (voucherDTO.getIsHot() != null) {
            existing.setHot(voucherDTO.getIsHot());
        }
        if (voucherDTO.getUserId() != null) {
            User user = findUser(voucherDTO.getUserId());
            existing.setUser(user);
        }
    }

    @Transactional
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String voucherId) {
        Voucher voucher = findVoucher(voucherId);
        if (orderService != null) {
            orderService.deleteByVoucherId(voucher.getId());
        }
        voucherRepository.delete(voucher);
    }

    @Transactional
    @Override
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public VoucherDTO changeHotStatus(String id, VoucherDTO voucherDTO) {
        if (voucherDTO == null) {
            throw new IllegalArgumentException("Voucher payload cannot be null.");
        }
        Voucher voucher = findVoucher(id);
        voucher.setHot(Boolean.TRUE.equals(voucherDTO.getIsHot()));
        Voucher savedVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Transactional
    @Override
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public VoucherDTO changeStatus(String id, VoucherStatus status) {
        Voucher voucher = findVoucher(id);
        VoucherStatus currentStatus = voucher.getStatus();
        BigDecimal refundAmount = null;
        boolean validTransition = currentStatus == VoucherStatus.REGISTERED
                && (status == VoucherStatus.PAID || status == VoucherStatus.CANCELED);
        if (!validTransition && status != currentStatus) {
            throw new IllegalArgumentException(
                    "Invalid transition. Manager can only change REGISTERED to PAID or CANCELED."
            );
        }
        if (status == VoucherStatus.PAID || status == VoucherStatus.CANCELED) {
            ensureOrderedVoucher(voucher);
        }

        if (status == VoucherStatus.CANCELED && voucher.getUser() != null) {
            User user = voucher.getUser();
            BigDecimal refund = BigDecimal.valueOf(voucher.getPrice());
            BigDecimal currentBalance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
            user.setBalance(currentBalance.add(refund));
            userRepository.save(user);
            refundAmount = refund;
        }

        voucher.setStatus(status);
        Voucher savedVoucher = voucherRepository.save(voucher);
        if (orderService != null) {
            orderService.syncStatusWithVoucher(savedVoucher, status);
        }
        if (eventPublisher != null) {
            eventPublisher.publishEvent(
                    VoucherStatusChangedEvent.of(
                            savedVoucher.getId(),
                            savedVoucher.getUser() == null ? null : savedVoucher.getUser().getId(),
                            currentStatus,
                            status,
                            refundAmount
                    )
            );
        }
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    public List<VoucherDTO> findAllByUserId(String userId) {
        return voucherRepository.findAllByUserId(UUID.fromString(userId))
                .stream()
                .map(voucherMapper::toVoucherDTO)
                .toList();
    }

    @Override
    public Page<VoucherDTO> findAll(VoucherCatalogFilter filter, Pageable pageable) {
        VoucherCatalogFilter safeFilter = filter == null ? VoucherCatalogFilter.empty() : filter;

        Specification<Voucher> spec = Specification
                .where(VoucherSpecification.hasKeyword(safeFilter.getKeyword()))
                .and(VoucherSpecification.hasTourType(safeFilter.getTourType()))
                .and(VoucherSpecification.hasTransferType(safeFilter.getTransferType()))
                .and(VoucherSpecification.hasHotelType(safeFilter.getHotelType()))
                .and(VoucherSpecification.hasStatus(safeFilter.getStatus()))
                .and(VoucherSpecification.hasHot(safeFilter.getHot()))
                .and(VoucherSpecification.hasMinPrice(safeFilter.getMinPrice()))
                .and(VoucherSpecification.hasMaxPrice(safeFilter.getMaxPrice()))
                .and(VoucherSpecification.hasArrivalDateFrom(safeFilter.getArrivalDateFrom()))
                .and(VoucherSpecification.hasArrivalDateTo(safeFilter.getArrivalDateTo()))
                .and(VoucherSpecification.hasEvictionDateFrom(safeFilter.getEvictionDateFrom()))
                .and(VoucherSpecification.hasEvictionDateTo(safeFilter.getEvictionDateTo()))
                .and(VoucherSpecification.hasAssignedUser(safeFilter.getAssignedToUser()));

        return voucherRepository
                .findAll(spec, pageable)
                .map(voucherMapper::toVoucherDTO);
    }
}
