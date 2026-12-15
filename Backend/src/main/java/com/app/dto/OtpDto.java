package com.app.dto;

import com.app.entities.Otp;
import com.app.entities.Order;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpDto {
    private Long id;

    @NotNull(message = "Order ID is required")
    private Long orderId;

    private String otpCode;
    private LocalDate generationDate;
    private LocalDate verificationDate;

    public static OtpDto fromEntity(Otp otp) {
        if (otp == null) return null;
        return OtpDto.builder()
                .id(otp.getId())
                .orderId(otp.getOrder() != null ? otp.getOrder().getId() : null)
                .otpCode(otp.getOtp_code())
                .generationDate(otp.getGenerationDate())
                .verificationDate(otp.getVerificationDate())
                .build();
    }

    public Otp toEntity(Order order) {
        Otp otp = new Otp();
        otp.setId(this.id);
        otp.setOrder(order);
        otp.setOtp_code(this.otpCode);
        otp.setGenerationDate(this.generationDate);
        otp.setVerificationDate(this.verificationDate);
        return otp;
    }
}