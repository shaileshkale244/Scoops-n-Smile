package com.app.service;

import com.app.dto.OrderDto;
import com.app.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    PageResponse<OrderDto> getAllOrdersByCustomer(Long cid, Pageable pageable);

    PageResponse<OrderDto> getAllOrdersByStatus(String status, Pageable pageable);

    PageResponse<OrderDto> getAllOrders(Pageable pageable);

    OrderDto getOrderById(Long id);

    OrderDto createOrder(OrderDto.OrderRequestDto orderRequest);

    OrderDto updateOrderStatus(Long oid, String status);

    String deleteOrder(Long id);
}
