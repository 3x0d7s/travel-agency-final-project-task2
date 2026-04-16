package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.model.Voucher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VoucherMapper {
    @Mapping(target = "id", expression = "java(voucherDTO.getId() == null ? null : java.util.UUID.fromString(voucherDTO.getId()))")
    @Mapping(target = "tourType", expression = "java(voucherDTO.getTourType() == null ? null : com.epam.finaltask.model.TourType.valueOf(voucherDTO.getTourType()))")
    @Mapping(target = "transferType", expression = "java(voucherDTO.getTransferType() == null ? null : com.epam.finaltask.model.TransferType.valueOf(voucherDTO.getTransferType()))")
    @Mapping(target = "hotelType", expression = "java(voucherDTO.getHotelType() == null ? null : com.epam.finaltask.model.HotelType.valueOf(voucherDTO.getHotelType()))")
    @Mapping(target = "status", expression = "java(voucherDTO.getStatus() == null ? null : com.epam.finaltask.model.VoucherStatus.valueOf(voucherDTO.getStatus()))")
    @Mapping(target = "hot", source = "isHot")
    @Mapping(target = "user", ignore = true)
    Voucher toVoucher(VoucherDTO voucherDTO);

    @Mapping(target = "id", expression = "java(voucher.getId() == null ? null : voucher.getId().toString())")
    @Mapping(target = "tourType", expression = "java(voucher.getTourType() == null ? null : voucher.getTourType().name())")
    @Mapping(target = "transferType", expression = "java(voucher.getTransferType() == null ? null : voucher.getTransferType().name())")
    @Mapping(target = "hotelType", expression = "java(voucher.getHotelType() == null ? null : voucher.getHotelType().name())")
    @Mapping(target = "status", expression = "java(voucher.getStatus() == null ? null : voucher.getStatus().name())")
    @Mapping(target = "userId", expression = "java(voucher.getUser() == null ? null : voucher.getUser().getId())")
    @Mapping(target = "orderedByUsername", expression = "java(voucher.getUser() == null ? null : voucher.getUser().getUsername())")
    @Mapping(target = "orderedByFullName", expression = "java(voucher.getUser() == null ? null : voucher.getUser().getFirstName() + \" \" + voucher.getUser().getLastName())")
    @Mapping(target = "isHot", source = "hot")
    VoucherDTO toVoucherDTO(Voucher voucher);
}
