package com.app.service.Impl;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.app.dto.PaymentDto;
import com.app.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Value("${razorpay.key_id}")
    private String razorpayKeyId;

    @Value("${razorpay.key_secret}")
    private String razorpayKeySecret;

    @Override
    public String createOrder(PaymentDto paymentDto) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", (int) (paymentDto.getAmount() * 100)); // Amount is in the smallest currency unit
        orderRequest.put("currency", paymentDto.getCurrency());
        orderRequest.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = razorpayClient.orders.create(orderRequest);
        return order.toString();
    }

    @Override
    public Boolean handlePaymentSuccess(PaymentDto paymentDto) throws RazorpayException {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", paymentDto.getRazorpayOrderId());
            options.put("razorpay_payment_id", paymentDto.getRazorpayPaymentId());
            options.put("razorpay_signature", paymentDto.getRazorpaySignature());
            Utils.verifyPaymentSignature(options, razorpayKeySecret);
            return true;
        } catch (RazorpayException e) {
            throw new RazorpayException("Invalid signature");
        }
    }
}