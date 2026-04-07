package com.epam.finaltask.dto.user;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserProfileDTO {
    @Pattern(
            regexp = "^$|^\\+?[0-9\\-()\\s]{7,20}$",
            message = "{validation.user.phoneNumber.pattern}"
    )
    private String phoneNumber;

    @NotNull(message = "{validation.user.topUpAmount.required}")
    @DecimalMin(value = "0.0", inclusive = true, message = "{validation.user.topUpAmount.min}")
    private Double topUpAmount;
}
