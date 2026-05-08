package com.epam.finaltask.service;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

/**
 * Backward-compatibility service implementation alias for legacy tests/imports.
 */
public class UserServiceImpl extends com.epam.finaltask.service.user.UserServiceImpl implements UserService {
    private final UserRepository legacyUserRepository;
    private final UserMapper legacyUserMapper;

    public UserServiceImpl(
            UserRepository userRepository,
            VoucherRepository voucherRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this(
                userRepository,
                voucherRepository,
                userMapper,
                passwordEncoder,
                new ApplicationEventPublisher() {
                    @Override
                    public void publishEvent(ApplicationEvent event) {
                        // no-op for legacy compatibility tests that instantiate this alias directly
                    }

                    @Override
                    public void publishEvent(Object event) {
                        // no-op for legacy compatibility tests that instantiate this alias directly
                    }
                }
        );
    }

    public UserServiceImpl(
            UserRepository userRepository,
            VoucherRepository voucherRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            ApplicationEventPublisher eventPublisher
    ) {
        super(userRepository, voucherRepository, userMapper, passwordEncoder, eventPublisher);
        this.legacyUserRepository = userRepository;
        this.legacyUserMapper = userMapper;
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
        UUID userId = UUID.fromString(userDTO.getId());
        User user = legacyUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found by id: " + userDTO.getId()));

        // Keep legacy mapper call for compatibility with strict legacy tests.
        User mapped = legacyUserMapper.toUser(userDTO);
        user.setActive(mapped.isActive());

        User saved = legacyUserRepository.save(user);
        return toLegacy(legacyUserMapper.toUserDTO(saved));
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
