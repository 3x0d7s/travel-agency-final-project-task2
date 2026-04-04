package com.epam.finaltask.service.user;

import java.util.UUID;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.CreateUserException;

public interface UserService {
    UserDTO register(CreateUserDTO userDTO) throws CreateUserException;

    UserDTO updateUser(String username, UserDTO userDTO);

    UserDTO getUserByUsername(String username);
    UserDTO changeAccountStatus(UserDTO userDTO);
    UserDTO getUserById(UUID id);
}
