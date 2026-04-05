package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.api.ApiResponse;
import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.voucher.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vouchers")
@RequiredArgsConstructor
public class VoucherRestController {
    private final VoucherService voucherService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAll(
            @RequestParam(required = false) TourType tourType,
            @RequestParam(required = false) TransferType transferType,
            @RequestParam(required = false) HotelType hotelType,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Order.desc("isHot"), Sort.Order.asc("title"))
        );
        Page<VoucherDTO> results = voucherService.findAll(tourType, transferType, hotelType, maxPrice, pageable);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Vouchers fetched successfully", results.getContent())
        );
    }

    @GetMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<VoucherDTO>> findById(@PathVariable String voucherId) {
        VoucherDTO voucherDTO = voucherService.findById(voucherId);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Voucher fetched successfully", voucherDTO)
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAllByUserId(@PathVariable String userId) {
        List<VoucherDTO> vouchers = voucherService.findAllByUserId(userId);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "User vouchers fetched successfully", vouchers)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VoucherDTO>> createVoucher(@Valid @RequestBody VoucherDTO voucherDTO) {
        VoucherDTO created = voucherService.create(voucherDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.of(HttpStatus.CREATED, "Voucher is successfully created", created)
        );
    }

    @PatchMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<VoucherDTO>> updateVoucher(
            @PathVariable String voucherId,
            @RequestBody VoucherDTO voucherDTO
    ) {
        VoucherDTO updated = voucherService.update(voucherId, voucherDTO);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Voucher is successfully updated", updated)
        );
    }

    @DeleteMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteVoucher(@PathVariable String voucherId) {
        voucherService.delete(voucherId);
        return ResponseEntity.ok(
                ApiResponse.of(
                        HttpStatus.OK,
                        String.format("Voucher with Id %s has been deleted", voucherId),
                        Map.of("voucherId", voucherId)
                )
        );
    }

    @PatchMapping("/{voucherId}/status")
    public ResponseEntity<ApiResponse<VoucherDTO>> changeVoucherHotStatus(
            @PathVariable String voucherId,
            @RequestBody VoucherDTO voucherDTO
    ) {
        VoucherDTO updated = voucherService.changeHotStatus(voucherId, voucherDTO);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Voucher status is successfully changed", updated)
        );
    }

    @PatchMapping("/{voucherId}/workflow-status")
    public ResponseEntity<ApiResponse<VoucherDTO>> changeVoucherWorkflowStatus(
            @PathVariable String voucherId,
            @RequestParam VoucherStatus status
    ) {
        VoucherDTO updated = voucherService.changeStatus(voucherId, status);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Voucher workflow status is successfully changed", updated)
        );
    }

    @PostMapping("/{voucherId}/order/{userId}")
    public ResponseEntity<ApiResponse<VoucherDTO>> orderVoucher(
            @PathVariable String voucherId,
            @PathVariable String userId
    ) {
        VoucherDTO ordered = voucherService.order(voucherId, userId);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Voucher ordered successfully", ordered)
        );
    }
}
