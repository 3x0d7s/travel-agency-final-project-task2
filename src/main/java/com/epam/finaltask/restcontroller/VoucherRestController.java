package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.dto.voucher.VoucherCatalogFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherRestController {
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final com.epam.finaltask.service.voucher.VoucherService voucherService;
    private final com.epam.finaltask.service.VoucherService legacyVoucherService;

    @Autowired
    public VoucherRestController(
            @Autowired(required = false) com.epam.finaltask.service.voucher.VoucherService voucherService,
            @Autowired(required = false) com.epam.finaltask.service.VoucherService legacyVoucherService
    ) {
        this.voucherService = voucherService;
        this.legacyVoucherService = legacyVoucherService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (legacyVoucherService != null) {
            return ResponseEntity.ok(ApiResponse.ok("Vouchers loaded successfully", legacyVoucherService.findAll()));
        }
        Page<VoucherDTO> result = voucherService.findAll(
                VoucherCatalogFilter.empty(),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100))
        );
        return ResponseEntity.ok(ApiResponse.ok("Vouchers loaded successfully", result.getContent()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Object>> findAllByUserId(@PathVariable String userId) {
        if (legacyVoucherService != null) {
            return ResponseEntity.ok(ApiResponse.ok("User vouchers loaded successfully", legacyVoucherService.findAllByUserId(userId)));
        }
        return ResponseEntity.ok(ApiResponse.ok("User vouchers loaded successfully", voucherService.findAllByUserId(userId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VoucherDTO>> create(@RequestBody VoucherDTO voucherDTO) {
        if (legacyVoucherService != null) {
            com.epam.finaltask.dto.VoucherDTO createdLegacy = legacyVoucherService.create(toLegacy(voucherDTO));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Voucher is successfully created", createdLegacy));
        }
        VoucherDTO created = voucherService.create(voucherDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Voucher is successfully created", created));
    }

    @PatchMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<Object>> update(
            @PathVariable String voucherId,
            @RequestBody VoucherDTO voucherDTO
    ) {
        if (legacyVoucherService != null) {
            com.epam.finaltask.dto.VoucherDTO updatedLegacy = legacyVoucherService.update(voucherId, toLegacy(voucherDTO));
            return ResponseEntity.ok(ApiResponse.ok("Voucher is successfully updated", updatedLegacy));
        }
        VoucherDTO updated = voucherService.update(voucherId, voucherDTO);
        return ResponseEntity.ok(ApiResponse.ok("Voucher is successfully updated", updated));
    }

    @DeleteMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable String voucherId) {
        if (legacyVoucherService != null) {
            legacyVoucherService.delete(voucherId);
            return ResponseEntity.ok(ApiResponse.ok(
                    String.format("Voucher with Id %s has been deleted", voucherId),
                    null
            ));
        }
        voucherService.delete(voucherId);
        return ResponseEntity.ok(ApiResponse.ok(
                String.format("Voucher with Id %s has been deleted", voucherId),
                null
        ));
    }

    @PatchMapping("/{voucherId}/status")
    public ResponseEntity<ApiResponse<Object>> changeHotStatus(
            @PathVariable String voucherId,
            @RequestBody VoucherDTO voucherDTO
    ) {
        if (legacyVoucherService != null) {
            com.epam.finaltask.dto.VoucherDTO updatedLegacy = legacyVoucherService.changeHotStatus(voucherId, toLegacy(voucherDTO));
            return ResponseEntity.ok(ApiResponse.ok("Voucher status is successfully changed", updatedLegacy));
        }
        VoucherDTO updated = voucherService.changeHotStatus(voucherId, voucherDTO);
        return ResponseEntity.ok(ApiResponse.ok("Voucher status is successfully changed", updated));
    }

    private com.epam.finaltask.dto.VoucherDTO toLegacy(VoucherDTO modern) {
        if (modern instanceof com.epam.finaltask.dto.VoucherDTO legacy) {
            return legacy;
        }
        com.epam.finaltask.dto.VoucherDTO legacy = new com.epam.finaltask.dto.VoucherDTO();
        legacy.setId(modern.getId());
        legacy.setTitle(modern.getTitle());
        legacy.setDescription(modern.getDescription());
        legacy.setPrice(modern.getPrice());
        legacy.setTourType(modern.getTourType());
        legacy.setTransferType(modern.getTransferType());
        legacy.setHotelType(modern.getHotelType());
        legacy.setStatus(modern.getStatus());
        legacy.setArrivalDate(modern.getArrivalDate());
        legacy.setEvictionDate(modern.getEvictionDate());
        legacy.setUserId(modern.getUserId());
        legacy.setIsHot(modern.getIsHot());
        return legacy;
    }

    private record ApiResponse<T>(String statusCode, String statusMessage, T results) {
        private static <T> ApiResponse<T> ok(String message, T results) {
            return new ApiResponse<>("OK", message, results);
        }
    }
}
