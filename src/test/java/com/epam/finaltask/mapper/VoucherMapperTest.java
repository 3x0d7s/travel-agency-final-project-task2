package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoucherMapperTest {

    private final VoucherMapper mapper = Mappers.getMapper(VoucherMapper.class);

    @Test
    void toVoucherDTO_MapsHotFlag() {
        Voucher voucher = new Voucher();
        voucher.setHot(true);
        voucher.setStatus(VoucherStatus.REGISTERED);
        voucher.setTourType(TourType.ADVENTURE);
        voucher.setTransferType(TransferType.PLANE);
        voucher.setHotelType(HotelType.THREE_STARS);
        voucher.setTitle("Hot voucher");
        voucher.setPrice(100.0);

        VoucherDTO dto = mapper.toVoucherDTO(voucher);

        assertEquals(Boolean.TRUE, dto.getIsHot());
    }

    @Test
    void toVoucher_MapsHotFlag() {
        VoucherDTO dto = VoucherDTO.builder()
                .title("Voucher")
                .price(100.0)
                .tourType(TourType.ADVENTURE.name())
                .transferType(TransferType.PLANE.name())
                .hotelType(HotelType.THREE_STARS.name())
                .status(VoucherStatus.REGISTERED.name())
                .isHot(Boolean.TRUE)
                .build();

        Voucher voucher = mapper.toVoucher(dto);

        assertTrue(voucher.isHot());
    }
}
