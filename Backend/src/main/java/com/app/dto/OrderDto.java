package com.app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private LocalDate orderDate;
    private String status;
    private Double totalAmount;
    private List<OrderItemDto> items;

    public static OrderDto fromEntity(com.app.entities.Order order) {
        if (order == null) return null;
        return OrderDto.builder()
                .id(order.getId())
                .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
                .customerName(order.getCustomer() != null ? order.getCustomer().getName() : null)
                .orderDate(order.getOrderDate())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .totalAmount(order.getItems().stream()
                        .mapToDouble(com.app.entities.Order_Item::getSubtotal)
                        .sum())
                .items(order.getItems().stream()
                        .map(OrderItemDto::fromEntity)
                        .toList())
                .build();
    }
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OrderItemDto {
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private Double price;
    private Double subtotal;

    static OrderItemDto fromEntity(com.app.entities.Order_Item item) {
        if (item == null) return null;
        return OrderItemDto.builder()
                .id(item.getId())
                .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                .productName(item.getProduct() != null ? item.getProduct().getName() : null)
                .quantity(item.getQuantity())
                .price(item.getProduct() != null ? item.getProduct().getPrice() : null)
                .subtotal(item.getSubtotal())
                .build();
    }
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OrderRequestDto {
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Products list is required")
    @Size(min = 1, message = "At least one product is required")
    private List<OrderItemRequestDto> products;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OrderItemRequestDto {
    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    private int quantity;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OrderStatusUpdateDto {
    @NotNull(message = "Status is required")
    private String status;
}