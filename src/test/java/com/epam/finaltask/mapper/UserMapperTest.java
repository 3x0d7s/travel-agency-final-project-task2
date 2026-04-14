package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.model.AuthProvider;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toUserDTO_MapsAllFields() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);
        user.setUsername("john");
        user.setEmail("john@example.com");
        user.setRole(Role.USER);
        user.setBalance(BigDecimal.valueOf(150.50));
        user.setPhoneNumber("+380123456789");
        user.setActive(true);

        UserDTO dto = mapper.toUserDTO(user);

        assertEquals(id.toString(), dto.getId());
        assertEquals("john", dto.getUsername());
        assertEquals("john@example.com", dto.getEmail());
        assertEquals(Role.USER.name(), dto.getRole());
        assertEquals(150.50, dto.getBalance());
        assertEquals("+380123456789", dto.getPhoneNumber());
    }

    @Test
    void toUserDTO_NullIdAndRole_ReturnsNullFields() {
        User user = new User();
        user.setId(null);
        user.setRole(null);
        user.setBalance(null);
        user.setUsername("anon");

        UserDTO dto = mapper.toUserDTO(user);

        assertNull(dto.getId());
        assertNull(dto.getRole());
        assertNull(dto.getBalance());
    }

    @Test
    void toUser_FromUserDTO_MapsAllFields() {
        UserDTO dto = new UserDTO();
        UUID id = UUID.randomUUID();
        dto.setId(id.toString());
        dto.setUsername("alice");
        dto.setEmail("alice@example.com");
        dto.setRole(Role.ADMIN.name());
        dto.setBalance(200.0);
        dto.setPhoneNumber("+380987654321");

        User user = mapper.toUser(dto);

        assertEquals(id, user.getId());
        assertEquals("alice", user.getUsername());
        assertEquals("alice@example.com", user.getEmail());
        assertEquals(Role.ADMIN, user.getRole());
        assertEquals(BigDecimal.valueOf(200.0), user.getBalance());
    }

    @Test
    void toUser_FromUserDTO_NullIdAndRole_ReturnsNullFields() {
        UserDTO dto = new UserDTO();
        dto.setId(null);
        dto.setRole(null);
        dto.setBalance(null);

        User user = mapper.toUser(dto);

        assertNull(user.getId());
        assertNull(user.getRole());
        assertNull(user.getBalance());
    }

    @Test
    void toUser_FromCreateUserDTO_SetsDefaultsAndMapsNames() {
        CreateUserDTO createDto = new CreateUserDTO();
        createDto.setFirstname("Jane");
        createDto.setLastname("Doe");
        createDto.setUsername("janedoe");
        createDto.setEmail("jane@example.com");
        createDto.setPassword("Secret1!");
        createDto.setRepeatPassword("Secret1!");
        createDto.setPhoneNumber("+380111222333");

        User user = mapper.toUser(createDto);

        assertEquals("Jane", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals("janedoe", user.getUsername());
        assertEquals("jane@example.com", user.getEmail());
        assertEquals(Role.USER, user.getRole());
        assertEquals(AuthProvider.LOCAL, user.getProvider());
        assertEquals(BigDecimal.ZERO, user.getBalance());
        assertTrue(user.isActive());
        assertNull(user.getId());
    }
}
