package com.epam.finaltask.service.user;

import java.util.UUID;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UpdateUserRoleDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserDTO register(CreateUserDTO userDTO) throws CreateUserException;

    UserDTO updateUser(String username, UserDTO userDTO);

    UserDTO getUserByUsername(String username);

    UserDTO changeAccountStatus(UserDTO userDTO);

    UserDTO changeAccountRole(UpdateUserRoleDTO userDTO);

    boolean hasPendingVouchers(UUID userId);

    UserDTO getUserById(UUID id);

    Page<UserDTO> findAll(Pageable pageable);
}
