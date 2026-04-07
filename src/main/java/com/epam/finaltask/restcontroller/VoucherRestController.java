package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.voucher.VoucherDTO;
import com.epam.finaltask.service.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vouchers")
@RequiredArgsConstructor
public class VoucherRestController {
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final VoucherService voucherService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> findAll() {
        Page<VoucherDTO> page = voucherService.findAll(
                null,
                null,
                null,
                null,
                PageRequest.of(DEFAULT_PAGE, DEFAULT_PAGE_SIZE)
        );
        return ResponseEntity.ok(ApiResponse.ok("Vouchers loaded successfully", page.getContent()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Object>> findAllByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.ok("User vouchers loaded successfully", voucherService.findAllByUserId(userId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> create(@RequestBody VoucherDTO voucherDTO) {
        VoucherDTO created = voucherService.create(voucherDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Voucher is successfully created", created));
    }

    @PatchMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<Object>> update(
            @PathVariable String voucherId,
            @RequestBody VoucherDTO voucherDTO
    ) {
        VoucherDTO updated = voucherService.update(voucherId, voucherDTO);
        return ResponseEntity.ok(ApiResponse.ok("Voucher is successfully updated", updated));
    }

    @DeleteMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable String voucherId) {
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
        VoucherDTO updated = voucherService.changeHotStatus(voucherId, voucherDTO);
        return ResponseEntity.ok(ApiResponse.ok("Voucher status is successfully changed", updated));
    }

    private record ApiResponse<T>(String statusCode, String statusMessage, T results) {
        private static <T> ApiResponse<T> ok(String message, T results) {
            return new ApiResponse<>("OK", message, results);
        }
    }
}
