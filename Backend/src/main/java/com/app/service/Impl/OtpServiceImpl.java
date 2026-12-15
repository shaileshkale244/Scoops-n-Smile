package com.app.service.Impl;

import java.time.LocalDate;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.OtpDto;
import com.app.entities.Order;
import com.app.entities.Otp;
import com.app.repository.OrderRepository;
import com.app.repository.OtpRepository;
import com.app.service.OtpService;

@Service
@Transactional
public class OtpServiceImpl implements OtpService {

	private static final int OTP_LENGTH = 6;

	@Autowired
	private OtpRepository otpRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Override
	public OtpDto createOtp(OtpDto otpDto) {
		Order order = orderRepository.findById(otpDto.getOrderId())
				.orElseThrow(() -> new CustomException("Order not found with id: " + otpDto.getOrderId()));

		Random random = new Random();
		Otp otp = new Otp();
		StringBuilder otpcode = new StringBuilder();
		for (int i = 0; i < OTP_LENGTH; i++) {
			otpcode.append(random.nextInt(10));
		}
		otp.setOtp_code(otpcode.toString());
		otp.setOrder(order);
		otp.setGenerationDate(LocalDate.now());

		Otp savedOtp = otpRepository.save(otp);
		return OtpDto.fromEntity(savedOtp);
	}

	@Override
	public OtpDto getOtpById(Long id) {
		Otp otp = otpRepository.findById(id)
				.orElseThrow(() -> new CustomException("OTP not found with id: " + id));
		return OtpDto.fromEntity(otp);
	}

	@Override
	public OtpDto getOtpByOrderId(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new CustomException("Order not found with id: " + orderId));
		Otp otp = otpRepository.findByOrder(order)
				.orElseThrow(() -> new CustomException("OTP not found for order: " + orderId));
		return OtpDto.fromEntity(otp);
	}

	@Override
	public Boolean validateOtp(Long orderId, String otpCode) {
		try {
			OtpDto otpDto = getOtpByOrderId(orderId);
			if (otpDto != null && otpDto.getOtpCode().equals(otpCode)) {
				// Mark as verified
				Otp otp = otpRepository.findById(otpDto.getId()).orElseThrow();
				otp.setVerificationDate(LocalDate.now());
				otpRepository.save(otp);
				return true;
			}
			return false;
		} catch (CustomException e) {
			return false;
		}
	}
}
