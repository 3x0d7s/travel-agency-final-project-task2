package com.epam.finaltask.service;

import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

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
}
