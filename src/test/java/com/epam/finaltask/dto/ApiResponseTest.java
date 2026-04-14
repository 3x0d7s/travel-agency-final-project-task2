package com.epam.finaltask.dto;

import com.epam.finaltask.dto.api.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ApiResponseTest {

    @Test
    void of_WithPayload_ReturnsPopulatedResponse() {
        ApiResponse<String> response = ApiResponse.of(HttpStatus.OK, "success", "data");

        assertEquals("OK", response.getStatusCode());
        assertEquals("success", response.getStatusMessage());
        assertEquals("data", response.getResults());
    }

    @Test
    void of_WithNullResults_ReturnsNullResults() {
        ApiResponse<Object> response = ApiResponse.of(HttpStatus.BAD_REQUEST, "error", null);

        assertEquals("BAD_REQUEST", response.getStatusCode());
        assertEquals("error", response.getStatusMessage());
        assertNull(response.getResults());
    }

    @Test
    void of_CreatedStatus_MapsCorrectly() {
        ApiResponse<Integer> response = ApiResponse.of(HttpStatus.CREATED, "created", 1);

        assertEquals("CREATED", response.getStatusCode());
        assertEquals("created", response.getStatusMessage());
        assertEquals(1, response.getResults());
    }

    @Test
    void defaultConstructor_CreatesEmptyResponse() {
        ApiResponse<String> response = new ApiResponse<>();

        assertNull(response.getStatusCode());
        assertNull(response.getStatusMessage());
        assertNull(response.getResults());
    }
}
