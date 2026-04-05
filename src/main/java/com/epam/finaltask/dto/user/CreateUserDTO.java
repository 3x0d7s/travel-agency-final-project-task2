package com.epam.finaltask.dto.user;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDTO {
    @NotBlank(message = "{validation.user.firstName.required}")
    @Size(max = 100, message = "{validation.user.firstName.size}")
    private String firstname;

    @NotBlank(message = "{validation.user.lastName.required}")
    @Size(max = 100, message = "{validation.user.lastName.size}")
    private String lastname;

    @NotBlank(message = "{validation.user.username.required}")
    @Size(min = 3, max = 100, message = "{validation.user.username.size}")
    private String username;

    @NotBlank(message = "{validation.user.email.required}")
    @Email(message = "{validation.user.email.invalid}")
    @Size(max = 255, message = "{validation.user.email.size}")
    private String email;

    @NotBlank(message = "{validation.user.password.required}")
    @Size(min = 8, max = 100, message = "{validation.user.password.size}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s]).{8,100}$",
            message = "{validation.user.password.pattern}"
    )
    private String password;

    @NotBlank(message = "{validation.user.repeatPassword.required}")
    private String repeatPassword;

    @Pattern(
            regexp = "^$|^\\+?[0-9\\-()\\s]{7,20}$",
            message = "{validation.user.phoneNumber.pattern}"
    )
    private String phoneNumber;

    @AssertTrue(message = "{validation.user.passwordMatch}")
    public boolean isPasswordMatch() {
        if (password == null || repeatPassword == null) {
            return false;
        }
        return password.equals(repeatPassword);
    }
}
