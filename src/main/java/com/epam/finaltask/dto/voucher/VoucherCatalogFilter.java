package com.epam.finaltask.dto.voucher;

import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class VoucherCatalogFilter {
    private final String keyword;
    private final TourType tourType;
    private final TransferType transferType;
    private final HotelType hotelType;
    private final VoucherStatus status;
    private final Boolean hot;
    private final Double minPrice;
    private final Double maxPrice;
    private final LocalDate arrivalDateFrom;
    private final LocalDate arrivalDateTo;
    private final LocalDate evictionDateFrom;
    private final LocalDate evictionDateTo;
    private final Boolean assignedToUser;

    public static VoucherCatalogFilter empty() {
        return VoucherCatalogFilter.builder().build();
    }
}
