package com.epam.finaltask.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private String statusCode;
    private String statusMessage;
    private T results;

    public static <T> ApiResponse<T> of(HttpStatus status, String message, T results) {
        return ApiResponse.<T>builder()
                .statusCode(status.name())
                .statusMessage(message)
                .results(results)
                .build();
    }
}
