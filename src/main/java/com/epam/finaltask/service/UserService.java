package com.epam.finaltask.service;

import com.epam.finaltask.dto.UserDTO;
import java.util.UUID;

/**
 * Backward-compatibility service alias for legacy tests/imports.
 */
public interface UserService extends com.epam.finaltask.service.user.UserService {
    UserDTO register(UserDTO userDTO);

    UserDTO updateUser(String username, UserDTO userDTO);

    UserDTO getUserByUsername(String username);

    UserDTO changeAccountStatus(UserDTO userDTO);

    UserDTO getUserById(UUID id);
}
