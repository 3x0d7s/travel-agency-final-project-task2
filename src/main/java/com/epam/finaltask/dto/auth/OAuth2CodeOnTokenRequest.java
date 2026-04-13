package com.epam.finaltask.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OAuth2CodeOnTokenRequest {
    @NotBlank(message = "Google OAuth2 code is required.")
    private String code;
}
