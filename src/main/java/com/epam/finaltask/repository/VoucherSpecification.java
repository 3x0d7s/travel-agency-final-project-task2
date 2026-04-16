package com.epam.finaltask.repository;

import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Locale;

public final class VoucherSpecification {

    private VoucherSpecification() {}

    public static Specification<Voucher> hasKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return alwaysTrue();
        }

        String normalizedKeyword = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), normalizedKeyword),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), normalizedKeyword)
        );
    }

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

    public static Specification<Voucher> hasStatus(VoucherStatus status) {
        return (root, query, criteriaBuilder) ->
                status == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<Voucher> hasHot(Boolean hot) {
        return (root, query, criteriaBuilder) ->
                hot == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("isHot"), hot);
    }

    public static Specification<Voucher> hasMinPrice(Double minPrice) {
        return (root, query, cb) ->
                minPrice == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Voucher> hasMaxPrice(Double maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    public static Specification<Voucher> hasArrivalDateFrom(LocalDate arrivalDateFrom) {
        return (root, query, cb) ->
                arrivalDateFrom == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("arrivalDate"), arrivalDateFrom);
    }

    public static Specification<Voucher> hasArrivalDateTo(LocalDate arrivalDateTo) {
        return (root, query, cb) ->
                arrivalDateTo == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("arrivalDate"), arrivalDateTo);
    }

    public static Specification<Voucher> hasEvictionDateFrom(LocalDate evictionDateFrom) {
        return (root, query, cb) ->
                evictionDateFrom == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("evictionDate"), evictionDateFrom);
    }

    public static Specification<Voucher> hasEvictionDateTo(LocalDate evictionDateTo) {
        return (root, query, cb) ->
                evictionDateTo == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("evictionDate"), evictionDateTo);
    }

    public static Specification<Voucher> hasAssignedUser(Boolean assignedToUser) {
        return (root, query, cb) -> {
            if (assignedToUser == null) {
                return cb.conjunction();
            }
            return assignedToUser ? cb.isNotNull(root.get("user")) : cb.isNull(root.get("user"));
        };
    }

    public static Specification<Voucher> alwaysTrue() {
        return (root, query, cb) -> cb.conjunction();
    }
}
