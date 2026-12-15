package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.app.dto.ApiResponse;
import com.app.dto.OrderItemDto;
import com.app.dto.PageResponse;
import com.app.service.OrderItemService;

@RestController
@RequestMapping("/api/v1/order-items")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderItemDto>> createOrderItem(@Validated @RequestBody OrderItemDto orderItemDto) {
        try {
            OrderItemDto created = orderItemService.createOrderItem(orderItemDto);
            return ResponseEntity.status(201).body(ApiResponse.created(created, "Order item created successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderItemDto>> getOrderItemById(@PathVariable Long id) {
        try {
            OrderItemDto orderItem = orderItemService.getOrderItemById(id);
            return ResponseEntity.ok(ApiResponse.success(orderItem));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderItemDto>> updateOrderItem(
            @PathVariable Long id,
            @Validated @RequestBody OrderItemDto orderItemDto) {
        orderItemDto.setId(id);
        try {
            OrderItemDto updated = orderItemService.updateOrderItem(orderItemDto);
            return ResponseEntity.ok(ApiResponse.success(updated, "Order item updated"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOrderItem(@PathVariable Long id) {
        try {
            orderItemService.deleteOrderItem(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Order item deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PageResponse<OrderItemDto>>> getOrderItemsByOrder(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<OrderItemDto> orderItems = orderItemService.getOrderItemsByOrder(orderId, pageable);
        return ResponseEntity.ok(ApiResponse.success(orderItems));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<OrderItemDto>>> getAllOrderItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<OrderItemDto> orderItems = orderItemService.getAllOrderItems(pageable);
        return ResponseEntity.ok(ApiResponse.success(orderItems));
    }
}
