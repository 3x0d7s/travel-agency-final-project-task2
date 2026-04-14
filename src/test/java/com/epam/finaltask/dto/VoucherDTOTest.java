package com.epam.finaltask.dto;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoucherDTOTest {

    @Test
    void isDateRangeValid_NullDates_ReturnsTrue() {
        VoucherDTO dto = VoucherDTO.builder()
                .title("Test")
                .build();

        assertTrue(dto.isDateRangeValid());
    }

    @Test
    void isDateRangeValid_NullArrivalDate_ReturnsTrue() {
        VoucherDTO dto = VoucherDTO.builder()
                .evictionDate(LocalDate.of(2025, 6, 10))
                .build();

        assertTrue(dto.isDateRangeValid());
    }

    @Test
    void isDateRangeValid_NullEvictionDate_ReturnsTrue() {
        VoucherDTO dto = VoucherDTO.builder()
                .arrivalDate(LocalDate.of(2025, 6, 1))
                .build();

        assertTrue(dto.isDateRangeValid());
    }

    @Test
    void isDateRangeValid_ArrivalBeforeEviction_ReturnsTrue() {
        VoucherDTO dto = VoucherDTO.builder()
                .arrivalDate(LocalDate.of(2025, 6, 1))
                .evictionDate(LocalDate.of(2025, 6, 10))
                .build();

        assertTrue(dto.isDateRangeValid());
    }

    @Test
    void isDateRangeValid_SameDates_ReturnsTrue() {
        LocalDate date = LocalDate.of(2025, 6, 5);
        VoucherDTO dto = VoucherDTO.builder()
                .arrivalDate(date)
                .evictionDate(date)
                .build();

        assertTrue(dto.isDateRangeValid());
    }

    @Test
    void isDateRangeValid_EvictionBeforeArrival_ReturnsFalse() {
        VoucherDTO dto = VoucherDTO.builder()
                .arrivalDate(LocalDate.of(2025, 6, 10))
                .evictionDate(LocalDate.of(2025, 6, 1))
                .build();

        assertFalse(dto.isDateRangeValid());
    }
}
