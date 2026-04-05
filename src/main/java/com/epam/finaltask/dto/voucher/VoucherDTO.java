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

    @NotBlank(message = "Title is required.")
    @Size(max = 255, message = "Title must be at most 255 characters.")
    private String title;

    @Size(max = 1000, message = "Description must be at most 1000 characters.")
    private String description;

    @NotNull(message = "Price is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be greater than or equal to 0.")
    private Double price;

    @NotBlank(message = "Tour type is required.")
    private String tourType;

    @NotBlank(message = "Transfer type is required.")
    private String transferType;

    @NotBlank(message = "Hotel type is required.")
    private String hotelType;

    @NotBlank(message = "Status is required.")
    private String status;
    private LocalDate arrivalDate;
    private LocalDate evictionDate;
    private UUID userId;
    private Boolean isHot;

    @AssertTrue(message = "Eviction date must be after or equal to arrival date.")
    public boolean isDateRangeValid() {
        if (arrivalDate == null || evictionDate == null) {
            return true;
        }
        return !evictionDate.isBefore(arrivalDate);
    }
}
