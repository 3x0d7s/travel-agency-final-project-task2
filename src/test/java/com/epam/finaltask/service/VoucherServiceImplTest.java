package com.epam.finaltask.service;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.exception.InsufficientBalanceException;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import com.epam.finaltask.service.voucher.VoucherServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoucherServiceImplTest {
    @Mock
    private VoucherRepository voucherRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VoucherMapper voucherMapper;

    @InjectMocks
    private VoucherServiceImpl voucherService;

    @Test
    void order_BlockedUser_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);

        User blocked = new User();
        blocked.setId(UUID.fromString(userId));
        blocked.setRole(Role.USER);
        blocked.setActive(false);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(blocked));

        assertThrows(IllegalStateException.class, () -> voucherService.order(voucherId, userId));
    }

    @Test
    void order_ReservationOnly_KeepsRegisteredAndDoesNotChangeBalance() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);
        voucher.setPrice(150.0);

        User user = new User();
        user.setId(UUID.fromString(userId));
        user.setRole(Role.USER);
        user.setActive(true);
        user.setBalance(BigDecimal.valueOf(500.0));

        VoucherDTO mapped = new VoucherDTO();

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(user));
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherMapper.toVoucherDTO(any(Voucher.class))).thenReturn(mapped);

        voucherService.order(voucherId, userId);

        assertEquals(VoucherStatus.REGISTERED, voucher.getStatus());
        assertEquals(user.getId(), voucher.getUser().getId());
        assertEquals(BigDecimal.valueOf(500.0), user.getBalance());
    }

    @Test
    void order_AlreadyOwnedByAnotherUser_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        User owner = new User();
        owner.setId(UUID.randomUUID());

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);
        voucher.setUser(owner);

        User requester = new User();
        requester.setId(UUID.fromString(userId));
        requester.setRole(Role.USER);
        requester.setActive(true);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(requester));

        assertThrows(IllegalStateException.class, () -> voucherService.order(voucherId, userId));
    }

    @Test
    void order_NotRegisteredVoucher_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.PAID);

        User user = new User();
        user.setId(UUID.fromString(userId));
        user.setRole(Role.USER);
        user.setActive(true);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(user));

        assertThrows(IllegalStateException.class, () -> voucherService.order(voucherId, userId));
    }

    @Test
    void changeStatus_InvalidTransition_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.PAID);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));

        assertThrows(
                IllegalArgumentException.class,
                () -> voucherService.changeStatus(voucherId, VoucherStatus.CANCELED)
        );
    }

    @Test
    void changeStatus_RegisteredToPaid_IsAllowed() {
        String voucherId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherMapper.toVoucherDTO(any(Voucher.class))).thenReturn(new VoucherDTO());

        voucherService.changeStatus(voucherId, VoucherStatus.PAID);

        assertEquals(VoucherStatus.PAID, voucher.getStatus());
    }

    @Test
    void changeStatus_RegisteredToCanceled_IsAllowed() {
        String voucherId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherMapper.toVoucherDTO(any(Voucher.class))).thenReturn(new VoucherDTO());

        voucherService.changeStatus(voucherId, VoucherStatus.CANCELED);

        assertEquals(VoucherStatus.CANCELED, voucher.getStatus());
    }

    @Test
    void changeStatus_SameStatusForPaid_IsAllowed() {
        String voucherId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.PAID);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherMapper.toVoucherDTO(any(Voucher.class))).thenReturn(new VoucherDTO());

        voucherService.changeStatus(voucherId, VoucherStatus.PAID);

        assertEquals(VoucherStatus.PAID, voucher.getStatus());
    }

    @Test
    void pay_WithEnoughBalance_DeductsBalanceAndSetsPaid() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);
        voucher.setPrice(120.0);

        User user = new User();
        user.setId(UUID.fromString(userId));
        user.setRole(Role.USER);
        user.setActive(true);
        user.setBalance(BigDecimal.valueOf(300.0));
        voucher.setUser(user);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherMapper.toVoucherDTO(any(Voucher.class))).thenReturn(new VoucherDTO());

        voucherService.pay(voucherId, userId);

        assertEquals(VoucherStatus.PAID, voucher.getStatus());
        assertEquals(BigDecimal.valueOf(180.0), user.getBalance());
    }

    @Test
    void pay_WithInsufficientBalance_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);
        voucher.setPrice(220.0);

        User user = new User();
        user.setId(UUID.fromString(userId));
        user.setRole(Role.USER);
        user.setActive(true);
        user.setBalance(BigDecimal.valueOf(100.0));
        voucher.setUser(user);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(user));

        assertThrows(InsufficientBalanceException.class, () -> voucherService.pay(voucherId, userId));
    }

    @Test
    void pay_WithDifferentOwner_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();
        String userId = UUID.randomUUID().toString();

        Voucher voucher = new Voucher();
        voucher.setId(UUID.fromString(voucherId));
        voucher.setStatus(VoucherStatus.REGISTERED);
        voucher.setPrice(80.0);

        User owner = new User();
        owner.setId(UUID.randomUUID());
        voucher.setUser(owner);

        User payer = new User();
        payer.setId(UUID.fromString(userId));
        payer.setRole(Role.USER);
        payer.setActive(true);
        payer.setBalance(BigDecimal.valueOf(500.0));

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(voucher));
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(payer));

        assertThrows(IllegalStateException.class, () -> voucherService.pay(voucherId, userId));
    }

    @Test
    void create_NullStatus_SetsRegisteredByDefault() {
        VoucherDTO dto = new VoucherDTO();
        dto.setTitle("Sample Voucher");
        dto.setPrice(100.0);
        dto.setTourType(TourType.ADVENTURE.name());
        dto.setTransferType(TransferType.PLANE.name());
        dto.setHotelType(HotelType.THREE_STARS.name());

        Voucher mapped = new Voucher();
        mapped.setTitle(dto.getTitle());
        mapped.setPrice(dto.getPrice());
        mapped.setTourType(TourType.ADVENTURE);
        mapped.setTransferType(TransferType.PLANE);
        mapped.setHotelType(HotelType.THREE_STARS);
        mapped.setStatus(null);

        Voucher saved = new Voucher();
        saved.setStatus(VoucherStatus.REGISTERED);

        when(voucherMapper.toVoucher(dto)).thenReturn(mapped);
        when(voucherRepository.save(any(Voucher.class))).thenReturn(saved);
        when(voucherMapper.toVoucherDTO(saved)).thenReturn(new VoucherDTO());

        voucherService.create(dto);

        ArgumentCaptor<Voucher> captor = ArgumentCaptor.forClass(Voucher.class);
        verify(voucherRepository).save(captor.capture());
        assertEquals(VoucherStatus.REGISTERED, captor.getValue().getStatus());
    }

    @Test
    void create_NullPayload_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> voucherService.create(null));
    }

    @Test
    void create_NegativePrice_ThrowsException() {
        VoucherDTO dto = new VoucherDTO();
        Voucher mapped = new Voucher();
        mapped.setTitle("Bad voucher");
        mapped.setPrice(-1.0);
        mapped.setTourType(TourType.ADVENTURE);
        mapped.setTransferType(TransferType.PLANE);
        mapped.setHotelType(HotelType.THREE_STARS);
        mapped.setStatus(VoucherStatus.REGISTERED);

        when(voucherMapper.toVoucher(dto)).thenReturn(mapped);

        assertThrows(IllegalArgumentException.class, () -> voucherService.create(dto));
    }

    @Test
    void create_NullIsHot_SetsFalseByDefault() {
        VoucherDTO dto = new VoucherDTO();
        dto.setTitle("Default hot");
        dto.setPrice(120.0);
        dto.setTourType(TourType.ADVENTURE.name());
        dto.setTransferType(TransferType.PLANE.name());
        dto.setHotelType(HotelType.THREE_STARS.name());
        dto.setStatus(VoucherStatus.REGISTERED.name());
        dto.setIsHot(null);

        Voucher mapped = new Voucher();
        mapped.setTitle(dto.getTitle());
        mapped.setPrice(dto.getPrice());
        mapped.setTourType(TourType.ADVENTURE);
        mapped.setTransferType(TransferType.PLANE);
        mapped.setHotelType(HotelType.THREE_STARS);
        mapped.setStatus(VoucherStatus.REGISTERED);

        when(voucherMapper.toVoucher(dto)).thenReturn(mapped);
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(voucherMapper.toVoucherDTO(any(Voucher.class))).thenReturn(new VoucherDTO());

        voucherService.create(dto);

        ArgumentCaptor<Voucher> captor = ArgumentCaptor.forClass(Voucher.class);
        verify(voucherRepository).save(captor.capture());
        assertEquals(false, captor.getValue().isHot());
    }

    @Test
    void update_NegativePrice_ThrowsException() {
        String voucherId = UUID.randomUUID().toString();
        Voucher existing = new Voucher();
        existing.setId(UUID.fromString(voucherId));
        existing.setTitle("Voucher");
        existing.setPrice(100.0);
        existing.setTourType(TourType.ADVENTURE);
        existing.setTransferType(TransferType.PLANE);
        existing.setHotelType(HotelType.THREE_STARS);
        existing.setStatus(VoucherStatus.REGISTERED);

        VoucherDTO updateDto = new VoucherDTO();
        Voucher updates = new Voucher();
        updates.setPrice(-10.0);

        when(voucherRepository.findById(UUID.fromString(voucherId))).thenReturn(Optional.of(existing));
        when(voucherMapper.toVoucher(updateDto)).thenReturn(updates);

        assertThrows(IllegalArgumentException.class, () -> voucherService.update(voucherId, updateDto));
    }

    @Test
    void update_NullPayload_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> voucherService.update(UUID.randomUUID().toString(), null));
    }

    @Test
    void changeHotStatus_NullPayload_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> voucherService.changeHotStatus(UUID.randomUUID().toString(), null));
    }

    @Test
    void findAllByUserId_MapsEntitiesToDtos() {
        String userId = UUID.randomUUID().toString();
        Voucher voucher = new Voucher();
        voucher.setId(UUID.randomUUID());
        VoucherDTO dto = new VoucherDTO();
        dto.setId(voucher.getId().toString());

        when(voucherRepository.findAllByUserId(UUID.fromString(userId))).thenReturn(List.of(voucher));
        when(voucherMapper.toVoucherDTO(voucher)).thenReturn(dto);

        assertEquals(1, voucherService.findAllByUserId(userId).size());
    }
}
