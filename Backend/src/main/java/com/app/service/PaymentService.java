package com.app.service;

import com.app.dto.PaymentDto;
import com.razorpay.RazorpayException;

public interface PaymentService {
    String createOrder(PaymentDto paymentDto) throws RazorpayException;

    Boolean handlePaymentSuccess(PaymentDto paymentDto) throws RazorpayException;
}