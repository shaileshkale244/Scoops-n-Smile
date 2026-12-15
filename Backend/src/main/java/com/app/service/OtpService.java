package com.app.service;

import com.app.dto.OtpDto;

public interface OtpService {
    OtpDto createOtp(OtpDto otpDto);

    OtpDto getOtpById(Long id);

    OtpDto getOtpByOrderId(Long orderId);

    Boolean validateOtp(Long orderId, String otpCode);
}