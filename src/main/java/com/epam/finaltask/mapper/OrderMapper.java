package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.order.OrderDTO;
import com.epam.finaltask.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "id", expression = "java(order.getId() == null ? null : order.getId().toString())")
    @Mapping(target = "userId", expression = "java(order.getUser() == null ? null : order.getUser().getId())")
    @Mapping(target = "username", expression = "java(order.getUser() == null ? null : order.getUser().getUsername())")
    @Mapping(target = "voucherId", expression = "java(order.getVoucher() == null ? null : order.getVoucher().getId())")
    @Mapping(target = "voucherTitle", expression = "java(order.getVoucher() == null ? null : order.getVoucher().getTitle())")
    @Mapping(target = "status", expression = "java(order.getStatus() == null ? null : order.getStatus().name())")
    OrderDTO toDto(Order order);
}
