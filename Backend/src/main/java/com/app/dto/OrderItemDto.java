package com.app.dto;

import com.app.entities.Order;
import com.app.entities.Order_Item;
import com.app.entities.Product;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDto {
    private Long id;

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Product ID is required")
    private Long productId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;
    private Double subtotal;

    public static OrderItemDto fromEntity(Order_Item orderItem) {
        if (orderItem == null) return null;
        return OrderItemDto.builder()
                .id(orderItem.getId())
                .orderId(orderItem.getOrder() != null ? orderItem.getOrder().getId() : null)
                .productId(orderItem.getProduct() != null ? orderItem.getProduct().getId() : null)
                .quantity(orderItem.getQuantity())
                .subtotal(orderItem.getSubtotal())
                .build();
    }

    public Order_Item toEntity(Order order, Product product) {
        Order_Item orderItem = new Order_Item();
        orderItem.setId(this.id);
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(this.quantity);
        orderItem.setSubtotal(this.subtotal);
        return orderItem;
    }
}