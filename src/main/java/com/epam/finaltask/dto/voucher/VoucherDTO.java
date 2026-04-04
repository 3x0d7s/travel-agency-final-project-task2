package com.epam.finaltask.dto.voucher;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class VoucherDTO {
    private String id;
    private String title;
    private String description;
    private Double price;
    private String tourType;
    private String transferType;
    private String hotelType;
    private String status;
    private LocalDate arrivalDate;
    private LocalDate evictionDate;
    private UUID userId;
    private Boolean isHot;
}
