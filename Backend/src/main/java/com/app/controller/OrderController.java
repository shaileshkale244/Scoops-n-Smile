package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.ApiResponse;
import com.app.dto.OrderDto;
import com.app.dto.PageResponse;
import com.app.service.OrderService;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

	@Autowired
	private OrderService orderService;

	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<OrderDto>>> listAllOrders(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "desc") String sortDir) {

		Sort sort = sortDir.equalsIgnoreCase("desc")
				? Sort.by(sortBy).descending()
				: Sort.by(sortBy).ascending();
		Pageable pageable = PageRequest.of(page, size, sort);

		PageResponse<OrderDto> orders = orderService.getAllOrders(pageable);
		return ResponseEntity.ok(ApiResponse.success(orders));
	}

	@GetMapping("/status/{status}")
	public ResponseEntity<ApiResponse<PageResponse<OrderDto>>> listAllOrdersByStatus(
			@PathVariable String status,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
		PageResponse<OrderDto> orders = orderService.getAllOrdersByStatus(status, pageable);
		return ResponseEntity.ok(ApiResponse.success(orders));
	}

	@GetMapping("/customer/{customerId}")
	public ResponseEntity<ApiResponse<PageResponse<OrderDto>>> allOrderByCustomerId(
			@PathVariable Long customerId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
		PageResponse<OrderDto> orders = orderService.getAllOrdersByCustomer(customerId, pageable);
		return ResponseEntity.ok(ApiResponse.success(orders));
	}

	@GetMapping("/{ordId}")
	public ResponseEntity<ApiResponse<OrderDto>> getById(@PathVariable Long ordId) {
		OrderDto order = orderService.getOrderById(ordId);
		return ResponseEntity.ok(ApiResponse.success(order));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<OrderDto>> addOrder(@Validated @RequestBody OrderDto.OrderRequestDto orderRequest) {
		OrderDto order = orderService.createOrder(orderRequest);
		return ResponseEntity
				.status(201)
				.body(ApiResponse.created(order, "Order created successfully"));
	}

	@PutMapping("/{oid}")
	public ResponseEntity<ApiResponse<OrderDto>> editOrder(@PathVariable Long oid, @Validated @RequestBody OrderDto.OrderStatusUpdateDto statusUpdate) {
		OrderDto updatedOrder = orderService.updateOrderStatus(oid, statusUpdate.getStatus());
		return ResponseEntity.ok(ApiResponse.success(updatedOrder, "Order status updated successfully"));
	}

	@DeleteMapping("/{orderId}")
	public ResponseEntity<ApiResponse<String>> deleteOrder(@PathVariable Long orderId) {
		String message = orderService.deleteOrder(orderId);
		return ResponseEntity.ok(ApiResponse.success(message, "Order deleted successfully"));
	}
}
