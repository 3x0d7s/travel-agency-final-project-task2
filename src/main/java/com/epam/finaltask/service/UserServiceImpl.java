package com.epam.finaltask.service;

import com.epam.finaltask.dto.CreateUserDTO;
import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

/**
 * Backward-compatibility service implementation alias for legacy tests/imports.
 */
public class UserServiceImpl extends com.epam.finaltask.service.user.UserServiceImpl implements UserService {
    public UserServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        super(userRepository, userMapper, passwordEncoder);
    }

    @Override
    public UserDTO register(CreateUserDTO userDTO) throws CreateUserException {
        return (UserDTO) super.register(userDTO);
    }

    @Override
    public UserDTO updateUser(String username, UserDTO userDTO) {
        return (UserDTO) super.updateUser(username, userDTO);
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        return (UserDTO) super.getUserByUsername(username);
    }

    @Override
    public UserDTO changeAccountStatus(UserDTO userDTO) {
        return (UserDTO) super.changeAccountStatus(userDTO);
    }

    @Override
    public UserDTO getUserById(UUID id) {
        return (UserDTO) super.getUserById(id);
    }

    @Override
    public Page findAll(Pageable pageable) {
        return super.findAll(pageable);
    }
}
