package com.app.service;

import com.app.dto.OrderItemDto;
import com.app.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface OrderItemService {
    OrderItemDto createOrderItem(OrderItemDto orderItemDto);

    OrderItemDto getOrderItemById(Long id);

    OrderItemDto updateOrderItem(OrderItemDto orderItemDto);

    void deleteOrderItem(Long id);

    PageResponse<OrderItemDto> getOrderItemsByOrder(Long orderId, Pageable pageable);

    PageResponse<OrderItemDto> getAllOrderItems(Pageable pageable);
}