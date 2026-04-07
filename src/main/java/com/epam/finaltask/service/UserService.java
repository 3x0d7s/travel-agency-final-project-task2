package com.epam.finaltask.service;

import com.epam.finaltask.dto.CreateUserDTO;
import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Backward-compatibility service alias for legacy tests/imports.
 */
public interface UserService extends com.epam.finaltask.service.user.UserService {
    UserDTO register(CreateUserDTO userDTO) throws CreateUserException;

    UserDTO updateUser(String username, UserDTO userDTO);

    UserDTO getUserByUsername(String username);

    UserDTO changeAccountStatus(UserDTO userDTO);

    UserDTO getUserById(UUID id);

    Page findAll(Pageable pageable);
}
