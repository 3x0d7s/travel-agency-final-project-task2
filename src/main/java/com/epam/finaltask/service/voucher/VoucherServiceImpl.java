package com.epam.finaltask.service.voucher;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {
    private final VoucherRepository voucherRepository;
    private final UserRepository userRepository;
    private final VoucherMapper voucherMapper;

    private Voucher findVoucher(String voucherId) {
        return voucherRepository.findById(UUID.fromString(voucherId))
                .orElseThrow(() -> new IllegalArgumentException("Voucher not found by id: " + voucherId));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found by id: " + userId));
    }

    private void validateDates(Voucher voucher) {
        if (voucher.getArrivalDate() != null
                && voucher.getEvictionDate() != null
                && voucher.getEvictionDate().isBefore(voucher.getArrivalDate())) {
            throw new IllegalArgumentException("Eviction date cannot be before arrival date.");
        }
    }

    @Transactional
    @Override
    public VoucherDTO create(VoucherDTO voucherDTO) {
        Voucher voucher = voucherMapper.toVoucher(voucherDTO);
        validateDates(voucher);
        if (voucher.getStatus() == null) {
            voucher.setStatus(VoucherStatus.REGISTERED);
        }
        if (voucherDTO.getUserId() != null) {
            User user = findUser(voucherDTO.getUserId());
            voucher.setUser(user);
        }

        Voucher savedVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Transactional
    @Override
    public VoucherDTO order(String id, String userId) {
        Voucher voucher = findVoucher(id);
        User user = findUser(UUID.fromString(userId));

        voucher.setUser(user);
        if (voucher.getStatus() == null) {
            voucher.setStatus(VoucherStatus.REGISTERED);
        }

        Voucher savedVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Transactional
    @Override
    public VoucherDTO update(String id, VoucherDTO voucherDTO) {
        Voucher existing = findVoucher(id);
        Voucher updates = voucherMapper.toVoucher(voucherDTO);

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

        validateDates(existing);
        Voucher savedVoucher = voucherRepository.save(existing);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Transactional
    @Override
    public void delete(String voucherId) {
        Voucher voucher = findVoucher(voucherId);
        voucherRepository.delete(voucher);
    }

    @Transactional
    @Override
    public VoucherDTO changeHotStatus(String id, VoucherDTO voucherDTO) {
        Voucher voucher = findVoucher(id);
        voucher.setHot(Boolean.TRUE.equals(voucherDTO.getIsHot()));
        Voucher savedVoucher = voucherRepository.save(voucher);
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
    public List<VoucherDTO> findAllByTourType(TourType tourType) {
        return voucherRepository.findAllByTourType(tourType)
                .stream()
                .map(voucherMapper::toVoucherDTO)
                .toList();
    }

    @Override
    public List<VoucherDTO> findAllByTransferType(String transferType) {
        return voucherRepository.findAllByTransferType(TransferType.valueOf(transferType))
                .stream()
                .map(voucherMapper::toVoucherDTO)
                .toList();
    }

    @Override
    public List<VoucherDTO> findAllByPrice(Double price) {
        return voucherRepository.findAllByPrice(price)
                .stream()
                .map(voucherMapper::toVoucherDTO)
                .toList();
    }

    @Override
    public List<VoucherDTO> findAllByHotelType(HotelType hotelType) {
        return voucherRepository.findAllByHotelType(hotelType)
                .stream()
                .map(voucherMapper::toVoucherDTO)
                .toList();
    }

    @Override
    public List<VoucherDTO> findAll() {
        return voucherRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Voucher::isHot).reversed())
                .map(voucherMapper::toVoucherDTO)
                .toList();
    }
}
