package com.epam.finaltask.service;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.repository.UserRepository;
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
    public UserDTO register(UserDTO userDTO) {
        if (userDTO == null) {
            return null;
        }
        return toLegacy(super.updateUser(userDTO.getUsername(), userDTO));
    }

    @Override
    public UserDTO updateUser(String username, UserDTO userDTO) {
        return toLegacy(super.updateUser(username, userDTO));
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        return toLegacy(super.getUserByUsername(username));
    }

    @Override
    public UserDTO changeAccountStatus(UserDTO userDTO) {
        return toLegacy(super.changeAccountStatus(userDTO));
    }

    @Override
    public UserDTO getUserById(UUID id) {
        return toLegacy(super.getUserById(id));
    }

    private UserDTO toLegacy(com.epam.finaltask.dto.user.UserDTO modern) {
        if (modern == null) {
            return null;
        }
        UserDTO legacy = new UserDTO();
        legacy.setId(modern.getId());
        legacy.setUsername(modern.getUsername());
        legacy.setRole(modern.getRole());
        legacy.setVouchers(modern.getVouchers());
        legacy.setPhoneNumber(modern.getPhoneNumber());
        legacy.setBalance(modern.getBalance());
        legacy.setActive(modern.isActive());
        return legacy;
    }
}
