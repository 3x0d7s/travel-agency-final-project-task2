package com.epam.finaltask.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Builder
@Getter
public class VoucherDTO {
    private final String id;
    private final String title;
    private final String description;
    private final Double price;
    private final String tourType;
    private final String transferType;
    private final String hotelType;
    private final String status;
    private final LocalDate arrivalDate;
    private final LocalDate evictionDate;
    private final UUID userId;
    private final Boolean isHot;
}
