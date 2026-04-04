package com.epam.finaltask.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public class CreateUserDTO {
    private final String firstname;
    private final String lastname;
    private final String username;
    private final String email;
    private final String password;
    private final String repeatPassword;
    private String phoneNumber;
}
