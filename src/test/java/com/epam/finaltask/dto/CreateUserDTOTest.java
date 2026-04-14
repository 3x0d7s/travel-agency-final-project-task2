package com.epam.finaltask.dto;

import com.epam.finaltask.dto.user.CreateUserDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateUserDTOTest {

    @Test
    void isPasswordMatch_MatchingPasswords_ReturnsTrue() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setPassword("Secret1!");
        dto.setRepeatPassword("Secret1!");

        assertTrue(dto.isPasswordMatch());
    }

    @Test
    void isPasswordMatch_DifferentPasswords_ReturnsFalse() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setPassword("Secret1!");
        dto.setRepeatPassword("Different1!");

        assertFalse(dto.isPasswordMatch());
    }

    @Test
    void isPasswordMatch_NullPassword_ReturnsFalse() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setPassword(null);
        dto.setRepeatPassword("Secret1!");

        assertFalse(dto.isPasswordMatch());
    }

    @Test
    void isPasswordMatch_NullRepeatPassword_ReturnsFalse() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setPassword("Secret1!");
        dto.setRepeatPassword(null);

        assertFalse(dto.isPasswordMatch());
    }

    @Test
    void isPasswordMatch_BothNull_ReturnsFalse() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setPassword(null);
        dto.setRepeatPassword(null);

        assertFalse(dto.isPasswordMatch());
    }
}
