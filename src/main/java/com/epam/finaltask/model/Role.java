package com.epam.finaltask.model;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum Role {
    USER(Set.of(
            Permission.VOUCHER_READ,
            Permission.VOUCHER_ORDER
    )),
    MANAGER(Set.of(
            Permission.VOUCHER_READ,
            Permission.VOUCHER_ORDER,
            Permission.VOUCHER_MANAGE_HOT,
            Permission.VOUCHER_MANAGE_STATUS
    )),
    ADMIN(Set.of(
            Permission.VOUCHER_READ,
            Permission.VOUCHER_ORDER,
            Permission.VOUCHER_MANAGE_HOT,
            Permission.VOUCHER_MANAGE_STATUS,
            Permission.VOUCHER_MANAGE,
            Permission.USER_MANAGE_STATUS
    ));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<SimpleGrantedAuthority> getAuthorities() {
        Set<SimpleGrantedAuthority> authorities = permissions.stream()
                .map(permission -> new SimpleGrantedAuthority(permission.name()))
                .collect(Collectors.toSet());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + name()));
        return authorities;
    }
}
