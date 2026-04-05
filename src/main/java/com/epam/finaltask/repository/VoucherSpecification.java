package com.epam.finaltask.repository;

import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.Voucher;
import org.springframework.data.jpa.domain.Specification;

public final class VoucherSpecification {

    private VoucherSpecification() {}

    public static Specification<Voucher> hasTourType(TourType tourType) {
        return (root, query, criteriaBuilder) ->
                tourType == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("tourType"), tourType);
    }

    public static Specification<Voucher> hasTransferType(TransferType transferType) {
        return (root, query, criteriaBuilder) ->
                transferType == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("transferType"), transferType);
    }

    public static Specification<Voucher> hasHotelType(HotelType hotelType) {
        return (root, query, criteriaBuilder) ->
                hotelType == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("hotelType"), hotelType);
    }

    public static Specification<Voucher> hasMaxPrice(Double maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }
}
