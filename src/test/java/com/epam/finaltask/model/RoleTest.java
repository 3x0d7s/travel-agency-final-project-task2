package com.epam.finaltask.model;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RoleTest {

    @Test
    void userRole_AuthoritiesContainRoleAndUserPermissions() {
        Set<SimpleGrantedAuthority> authorities = Role.USER.getAuthorities();

        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_USER")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority(Permission.VOUCHER_READ.name())));
        assertTrue(authorities.contains(new SimpleGrantedAuthority(Permission.VOUCHER_ORDER.name())));
    }

    @Test
    void managerRole_AuthoritiesContainManagePermissions() {
        Set<SimpleGrantedAuthority> authorities = Role.MANAGER.getAuthorities();

        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_MANAGER")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority(Permission.VOUCHER_MANAGE_HOT.name())));
        assertTrue(authorities.contains(new SimpleGrantedAuthority(Permission.VOUCHER_MANAGE_STATUS.name())));
    }

    @Test
    void adminRole_AuthoritiesContainAdminPermissions() {
        Set<SimpleGrantedAuthority> authorities = Role.ADMIN.getAuthorities();

        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority(Permission.VOUCHER_MANAGE.name())));
        assertTrue(authorities.contains(new SimpleGrantedAuthority(Permission.USER_MANAGE_STATUS.name())));
    }
}
