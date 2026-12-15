package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.app.dto.ApiResponse;
import com.app.dto.BillDto;
import com.app.dto.PageResponse;
import com.app.service.BillService;

@RestController
@RequestMapping("/api/v1/bills")
public class BillController {

    @Autowired
    private BillService billService;

    @PostMapping
    public ResponseEntity<ApiResponse<BillDto>> createBill(@Validated @RequestBody BillDto billDto) {
        try {
            BillDto created = billService.generateBill(billDto);
            return ResponseEntity.status(201).body(ApiResponse.created(created, "Bill generated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BillDto>> getBillById(@PathVariable Long id) {
        try {
            BillDto bill = billService.getBillById(id);
            return ResponseEntity.ok(ApiResponse.success(bill));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<BillDto>> getBillByOrderId(@PathVariable Long orderId) {
        try {
            BillDto bill = billService.getBillByOrderId(orderId);
            return ResponseEntity.ok(ApiResponse.success(bill));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/payment-status")
    public ResponseEntity<ApiResponse<BillDto>> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            BillDto bill = billService.updatePaymentStatus(id, status);
            return ResponseEntity.ok(ApiResponse.success(bill, "Payment status updated"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BillDto>>> getAllBills(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<BillDto> bills = billService.getAllBills(pageable);
        return ResponseEntity.ok(ApiResponse.success(bills));
    }
}
