package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.app.dto.ApiResponse;
import com.app.dto.PaymentDto;
import com.app.service.PaymentService;
import com.razorpay.RazorpayException;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<ApiResponse<String>> createOrder(@Validated @RequestBody PaymentDto paymentDto) {
        try {
            String order = paymentService.createOrder(paymentDto);
            return ResponseEntity.ok(ApiResponse.success(order, "Payment order created successfully"));
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body(ApiResponse.error("Error creating Razorpay order: " + e.getMessage()));
        }
    }

    @PostMapping("/success")
    public ResponseEntity<ApiResponse<Boolean>> paymentSuccess(@Validated @RequestBody PaymentDto paymentDto) {
        try {
            Boolean success = paymentService.handlePaymentSuccess(paymentDto);
            return ResponseEntity.ok(ApiResponse.success(success, success ? "Payment verified successfully" : "Payment verification failed"));
        } catch (RazorpayException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid payment signature: " + e.getMessage()));
        }
    }
}