package com.epam.finaltask.dto.user;

import com.epam.finaltask.model.Role;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public class UpdateUserRoleDTO {
    private final String id;
    private final Role role;
}
