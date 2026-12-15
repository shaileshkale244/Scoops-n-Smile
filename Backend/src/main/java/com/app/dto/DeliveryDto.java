package com.app.dto;

import com.app.entities.Delivery;
import com.app.entities.Delivery_Person;
import com.app.entities.Order;
import com.app.entities.Otp;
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
public class DeliveryDto {
    private Long id;

    @NotNull(message = "Order ID is required")
    private Long orderId;

    private Long deliveryPersonId;
    private LocalDate date;
    private String status;
    private Long otpId;

    public static DeliveryDto fromEntity(Delivery delivery) {
        if (delivery == null) return null;
        return DeliveryDto.builder()
                .id(delivery.getId())
                .orderId(delivery.getOrder() != null ? delivery.getOrder().getId() : null)
                .deliveryPersonId(delivery.getDelivery_Person() != null ? delivery.getDelivery_Person().getId() : null)
                .date(delivery.getDate())
                .status(delivery.getStatus())
                .otpId(delivery.getOtp() != null ? delivery.getOtp().getId() : null)
                .build();
    }

    public Delivery toEntity(Order order, Delivery_Person deliveryPerson, Otp otp) {
        Delivery delivery = new Delivery();
        delivery.setId(this.id);
        delivery.setOrder(order);
        delivery.setDelivery_Person(deliveryPerson);
        delivery.setDate(this.date);
        delivery.setStatus(this.status);
        delivery.setOtp(otp);
        return delivery;
    }
}