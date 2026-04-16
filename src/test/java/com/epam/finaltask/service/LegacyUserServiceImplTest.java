package com.epam.finaltask.service;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LegacyUserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private VoucherRepository voucherRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void register_NullPayload_ReturnsNull() {
        UserServiceImpl service = new UserServiceImpl(userRepository, voucherRepository, userMapper, passwordEncoder);

        UserDTO result = service.register((UserDTO) null);

        assertNull(result);
    }

    @Test
    void register_NonNullPayload_DelegatesToUpdateAndMapsToLegacyDto() {
        UserServiceImpl service = new UserServiceImpl(userRepository, voucherRepository, userMapper, passwordEncoder);
        User existingUser = new User();
        existingUser.setUsername("legacy");
        when(userRepository.findUserByUsername("legacy")).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        com.epam.finaltask.dto.user.UserDTO modern = new com.epam.finaltask.dto.user.UserDTO();
        modern.setId(UUID.randomUUID().toString());
        modern.setUsername("legacy");
        modern.setRole(Role.USER.name());
        modern.setBalance(10.5);
        modern.setPhoneNumber("+380501112233");
        modern.setActive(true);
        when(userMapper.toUserDTO(existingUser)).thenReturn(modern);

        UserDTO input = new UserDTO();
        input.setUsername("legacy");
        UserDTO result = service.register(input);

        assertEquals("legacy", result.getUsername());
        assertEquals(Role.USER.name(), result.getRole());
        assertEquals(10.5, result.getBalance());
        assertTrue(result.isActive());
    }

    @Test
    void changeAccountStatus_UserNotFound_ThrowsException() {
        UserServiceImpl service = new UserServiceImpl(userRepository, voucherRepository, userMapper, passwordEncoder);
        String userId = UUID.randomUUID().toString();
        UserDTO input = new UserDTO();
        input.setId(userId);

        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.changeAccountStatus(input));
    }

    @Test
    void changeAccountStatus_UsesLegacyMapperForActiveFlag() {
        UserServiceImpl service = new UserServiceImpl(userRepository, voucherRepository, userMapper, passwordEncoder);
        String userId = UUID.randomUUID().toString();

        User persisted = new User();
        persisted.setId(UUID.fromString(userId));
        persisted.setActive(false);
        when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(persisted));

        UserDTO input = new UserDTO();
        input.setId(userId);
        input.setActive(true);

        User mappedFromLegacy = new User();
        mappedFromLegacy.setActive(true);
        when(userMapper.toUser(input)).thenReturn(mappedFromLegacy);
        when(userRepository.save(persisted)).thenReturn(persisted);

        com.epam.finaltask.dto.user.UserDTO modernSaved = new com.epam.finaltask.dto.user.UserDTO();
        modernSaved.setId(userId);
        modernSaved.setActive(true);
        modernSaved.setUsername("legacy");
        when(userMapper.toUserDTO(persisted)).thenReturn(modernSaved);

        UserDTO result = service.changeAccountStatus(input);

        assertTrue(persisted.isActive());
        assertTrue(result.isActive());
        verify(userMapper).toUser(input);
        verify(userRepository).save(persisted);
    }

    @Test
    void getUserById_MapsToLegacyDto() {
        UserServiceImpl service = new UserServiceImpl(userRepository, voucherRepository, userMapper, passwordEncoder);
        UUID id = UUID.randomUUID();
        User found = new User();
        found.setId(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(found));

        com.epam.finaltask.dto.user.UserDTO modern = new com.epam.finaltask.dto.user.UserDTO();
        modern.setId(id.toString());
        modern.setUsername("legacy");
        when(userMapper.toUserDTO(found)).thenReturn(modern);

        UserDTO result = service.getUserById(id);

        assertEquals(id.toString(), result.getId());
        assertEquals("legacy", result.getUsername());
    }
}
