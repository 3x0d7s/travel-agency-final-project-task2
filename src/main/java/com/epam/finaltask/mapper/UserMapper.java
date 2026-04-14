package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", expression = "java(userDTO.getId() == null ? null : java.util.UUID.fromString(userDTO.getId()))")
    @Mapping(target = "role", expression = "java(userDTO.getRole() == null ? null : com.epam.finaltask.model.Role.valueOf(userDTO.getRole()))")
    @Mapping(target = "balance", expression = "java(userDTO.getBalance() == null ? null : java.math.BigDecimal.valueOf(userDTO.getBalance()))")
    @Mapping(target = "provider", ignore = true)
    User toUser(UserDTO userDTO);

    @Mapping(target = "id", expression = "java(user.getId() == null ? null : user.getId().toString())")
    @Mapping(target = "role", expression = "java(user.getRole() == null ? null : user.getRole().name())")
    @Mapping(target = "balance", expression = "java(user.getBalance() == null ? null : user.getBalance().doubleValue())")
    UserDTO toUserDTO(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "firstName", source = "firstname")
    @Mapping(target = "lastName", source = "lastname")
    @Mapping(target = "role", constant = "USER")
    @Mapping(target = "provider", constant = "LOCAL")
    @Mapping(target = "balance", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "vouchers", ignore = true)
    User toUser(CreateUserDTO createUserDTO);
}
