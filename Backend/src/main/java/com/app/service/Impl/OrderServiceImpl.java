package com.app.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.OrderDto;
import com.app.dto.PageResponse;
import com.app.entities.Customer;
import com.app.entities.Order;
import com.app.entities.OrderStatus;
import com.app.entities.Order_Item;
import com.app.entities.Product;
import com.app.repository.CustomerRepository;
import com.app.repository.OrderRepository;
import com.app.repository.ProductRepository;
import com.app.service.BillService;
import com.app.service.OrderService;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private BillService billService;

	@Override
	public PageResponse<OrderDto> getAllOrdersByCustomer(Long cid, Pageable pageable) {
		Customer customer = customerRepository.findById(cid)
				.orElseThrow(() -> new CustomException("Customer not found with id: " + cid));
		Page<Order> page = orderRepository.findAllByCustomer(customer, pageable);
		return PageResponse.of(page.map(OrderDto::fromEntity));
	}

	@Override
	public PageResponse<OrderDto> getAllOrdersByStatus(String status, Pageable pageable) {
		OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
		Page<Order> page = orderRepository.findAllByStatus(orderStatus, pageable);
		return PageResponse.of(page.map(OrderDto::fromEntity));
	}

	@Override
	public PageResponse<OrderDto> getAllOrders(Pageable pageable) {
		Page<Order> page = orderRepository.findAll(pageable);
		return PageResponse.of(page.map(OrderDto::fromEntity));
	}

	@Override
	public OrderDto getOrderById(Long id) {
		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new CustomException("Order not found with id: " + id));
		return OrderDto.fromEntity(order);
	}

	@Override
	public OrderDto createOrder(OrderDto.OrderRequestDto orderRequest) {
		// Validate customer
		Customer customer = customerRepository.findById(orderRequest.getCustomerId())
				.orElseThrow(() -> new CustomException("Customer not found with id: " + orderRequest.getCustomerId()));

		// Create new order
		Order order = new Order();
		order.setCustomer(customer);
		order.setStatus(OrderStatus.PENDING);

		// Add products to the order
		for (OrderDto.OrderItemRequestDto pq : orderRequest.getProducts()) {
			Product product = productRepository.findById(pq.getProductId())
					.orElseThrow(() -> new CustomException("Product not found with id: " + pq.getProductId()));

			Order_Item orderItem = new Order_Item();
			orderItem.setProduct(product);
			orderItem.setQuantity(pq.getQuantity());
			orderItem.setSubtotal(product.getPrice() * pq.getQuantity());
			orderItem.setOrder(order);
			order.addOrderItem(orderItem);
		}

		// Save order
		Order savedOrder = orderRepository.save(order);

		// Bill Generation for order
		billService.generateBill(savedOrder);

		return OrderDto.fromEntity(savedOrder);
	}

	@Override
	public OrderDto updateOrderStatus(Long oid, String status) {
		Order order = orderRepository.findById(oid)
				.orElseThrow(() -> new CustomException("Order not found with id: " + oid));

		OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
		order.setStatus(newStatus);

		Order updatedOrder = orderRepository.save(order);
		return OrderDto.fromEntity(updatedOrder);
	}

	@Override
	public String deleteOrder(Long id) {
		if (!orderRepository.existsById(id)) {
			throw new CustomException("Order not found with id: " + id);
		}
		orderRepository.deleteById(id);
		return "Order deleted successfully";
	}

}
