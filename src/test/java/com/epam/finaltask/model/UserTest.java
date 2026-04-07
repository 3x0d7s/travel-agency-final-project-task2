package com.epam.finaltask.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void securityFlags_WhenActive_AreAllTrue() {
        User user = new User();
        user.setRole(Role.USER);
        user.setActive(true);

        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertTrue(user.isEnabled());
    }

    @Test
    void securityFlags_WhenBlocked_AreAllFalse() {
        User user = new User();
        user.setRole(Role.USER);
        user.setActive(false);

        assertFalse(user.isAccountNonExpired());
        assertFalse(user.isAccountNonLocked());
        assertFalse(user.isCredentialsNonExpired());
        assertFalse(user.isEnabled());
    }

    @Test
    void getAuthorities_DelegatesToRoleAuthorities() {
        User user = new User();
        user.setRole(Role.MANAGER);

        assertEquals(Role.MANAGER.getAuthorities(), user.getAuthorities());
    }
}
