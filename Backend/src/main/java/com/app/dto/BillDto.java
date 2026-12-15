package com.app.dto;

import com.app.entities.Bill;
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
public class BillDto {
    private Long id;

    @NotNull(message = "Order ID is required")
    private Long orderId;

    private LocalDate date;
    private Double total;
    private String paymentStatus;

    public static BillDto fromEntity(Bill bill) {
        if (bill == null) return null;
        return BillDto.builder()
                .id(bill.getId())
                .orderId(bill.getOrder() != null ? bill.getOrder().getId() : null)
                .date(bill.getDate())
                .total(bill.getTotal())
                .paymentStatus(bill.getPayment_status())
                .build();
    }

    public Bill toEntity(Order order) {
        Bill bill = new Bill();
        bill.setId(this.id);
        bill.setOrder(order);
        bill.setDate(this.date);
        bill.setTotal(this.total);
        bill.setPayment_status(this.paymentStatus);
        return bill;
    }
}