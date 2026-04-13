package com.epam.finaltask.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class OAuth2TokenResponse {
    private String accessToken;
    private String refreshToken;
}
