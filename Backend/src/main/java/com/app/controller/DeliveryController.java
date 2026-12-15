package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.app.dto.ApiResponse;
import com.app.dto.DeliveryDto;
import com.app.dto.PageResponse;
import com.app.service.DeliveryService;

@RestController
@RequestMapping("/api/v1/deliveries")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    @PostMapping
    public ResponseEntity<ApiResponse<DeliveryDto>> createDelivery(@Validated @RequestBody DeliveryDto deliveryDto) {
        try {
            DeliveryDto created = deliveryService.createDelivery(deliveryDto);
            return ResponseEntity.status(201).body(ApiResponse.created(created, "Delivery created successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeliveryDto>> getDeliveryById(@PathVariable Long id) {
        try {
            DeliveryDto delivery = deliveryService.getDeliveryById(id);
            return ResponseEntity.ok(ApiResponse.success(delivery));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<DeliveryDto>> getDeliveryByOrderId(@PathVariable Long orderId) {
        try {
            DeliveryDto delivery = deliveryService.getDeliveryByOrderId(orderId);
            return ResponseEntity.ok(ApiResponse.success(delivery));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DeliveryDto>> updateDelivery(
            @PathVariable Long id,
            @Validated @RequestBody DeliveryDto deliveryDto) {
        deliveryDto.setId(id);
        try {
            DeliveryDto updated = deliveryService.updateDelivery(deliveryDto);
            return ResponseEntity.ok(ApiResponse.success(updated, "Delivery updated"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDelivery(@PathVariable Long id) {
        try {
            deliveryService.deleteDelivery(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Delivery deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{orderId}/assign-delivery-person/{deliveryPersonId}")
    public ResponseEntity<ApiResponse<DeliveryDto>> assignDeliveryPerson(
            @PathVariable Long orderId,
            @PathVariable Long deliveryPersonId) {
        try {
            DeliveryDto delivery = deliveryService.assignDeliveryPerson(deliveryPersonId, orderId);
            return ResponseEntity.ok(ApiResponse.success(delivery, "Delivery person assigned"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{orderId}/verify-otp")
    public ResponseEntity<ApiResponse<Boolean>> verifyOtp(
            @PathVariable Long orderId,
            @RequestParam String otpCode) {
        try {
            Boolean verified = deliveryService.verifyOtp(orderId, otpCode);
            return ResponseEntity.ok(ApiResponse.success(verified, verified ? "OTP verified" : "Invalid OTP"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/delivery-person/{deliveryPersonId}")
    public ResponseEntity<ApiResponse<PageResponse<DeliveryDto>>> getDeliveriesByDeliveryPerson(
            @PathVariable Long deliveryPersonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<DeliveryDto> deliveries = deliveryService.getDeliveriesByDeliveryPerson(deliveryPersonId, pageable);
        return ResponseEntity.ok(ApiResponse.success(deliveries));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DeliveryDto>>> getAllDeliveries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<DeliveryDto> deliveries = deliveryService.getAllDeliveries(pageable);
        return ResponseEntity.ok(ApiResponse.success(deliveries));
    }
}
