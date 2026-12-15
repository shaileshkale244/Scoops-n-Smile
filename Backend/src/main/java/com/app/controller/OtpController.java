package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.app.dto.ApiResponse;
import com.app.dto.OtpDto;
import com.app.service.OtpService;

@RestController
@RequestMapping("/api/v1/otps")
public class OtpController {

    @Autowired
    private OtpService otpService;

    @PostMapping
    public ResponseEntity<ApiResponse<OtpDto>> createOtp(@Validated @RequestBody OtpDto otpDto) {
        try {
            OtpDto created = otpService.createOtp(otpDto);
            return ResponseEntity.status(201).body(ApiResponse.created(created, "OTP created successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OtpDto>> getOtpById(@PathVariable Long id) {
        try {
            OtpDto otp = otpService.getOtpById(id);
            return ResponseEntity.ok(ApiResponse.success(otp));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<OtpDto>> getOtpByOrderId(@PathVariable Long orderId) {
        try {
            OtpDto otp = otpService.getOtpByOrderId(orderId);
            return ResponseEntity.ok(ApiResponse.success(otp));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{orderId}/verify")
    public ResponseEntity<ApiResponse<Boolean>> verifyOtp(
            @PathVariable Long orderId,
            @RequestParam String otpCode) {
        try {
            Boolean verified = otpService.validateOtp(orderId, otpCode);
            return ResponseEntity.ok(ApiResponse.success(verified, verified ? "OTP verified" : "Invalid OTP"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
