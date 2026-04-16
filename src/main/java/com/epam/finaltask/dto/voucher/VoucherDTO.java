package com.epam.finaltask.dto.voucher;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "{validation.voucher.title.required}")
    @Size(max = 255, message = "{validation.voucher.title.size}")
    private String title;

    @Size(max = 1000, message = "{validation.voucher.description.size}")
    private String description;

    @NotNull(message = "{validation.voucher.price.required}")
    @DecimalMin(value = "0.0", inclusive = true, message = "{validation.voucher.price.min}")
    private Double price;

    @NotBlank(message = "{validation.voucher.tourType.required}")
    private String tourType;

    @NotBlank(message = "{validation.voucher.transferType.required}")
    private String transferType;

    @NotBlank(message = "{validation.voucher.hotelType.required}")
    private String hotelType;

    @NotBlank(message = "{validation.voucher.status.required}")
    private String status;
    private LocalDate arrivalDate;
    private LocalDate evictionDate;
    private UUID userId;
    private String orderedByUsername;
    private String orderedByFullName;
    private Boolean isHot;

    @AssertTrue(message = "{validation.voucher.dateRange}")
    public boolean isDateRangeValid() {
        if (arrivalDate == null || evictionDate == null) {
            return true;
        }
        return !evictionDate.isBefore(arrivalDate);
    }
}
