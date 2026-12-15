package com.app.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.OrderItemDto;
import com.app.dto.PageResponse;
import com.app.entities.Order;
import com.app.entities.Order_Item;
import com.app.entities.Product;
import com.app.repository.OrderItemRepository;
import com.app.repository.OrderRepository;
import com.app.repository.ProductRepository;
import com.app.service.OrderItemService;

@Service
@Transactional
public class OrderItemServiceImpl implements OrderItemService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository itemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public OrderItemDto createOrderItem(OrderItemDto orderItemDto) {
        Order order = orderRepository.findById(orderItemDto.getOrderId())
                .orElseThrow(() -> new CustomException("Order not found with id: " + orderItemDto.getOrderId()));
        Product product = productRepository.findById(orderItemDto.getProductId())
                .orElseThrow(() -> new CustomException("Product not found with id: " + orderItemDto.getProductId()));

        Order_Item orderItem = orderItemDto.toEntity(order, product);
        // Calculate subtotal based on product price and quantity
        orderItem.setSubtotal(product.getPrice() * orderItem.getQuantity());
        Order_Item saved = itemRepository.save(orderItem);
        return OrderItemDto.fromEntity(saved);
    }

    @Override
    public OrderItemDto getOrderItemById(Long id) {
        Order_Item orderItem = itemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Order item not found with id: " + id));
        return OrderItemDto.fromEntity(orderItem);
    }

    @Override
    public OrderItemDto updateOrderItem(OrderItemDto orderItemDto) {
        Order_Item orderItem = itemRepository.findById(orderItemDto.getId())
                .orElseThrow(() -> new CustomException("Order item not found with id: " + orderItemDto.getId()));

        if (orderItemDto.getQuantity() > 0) {
            orderItem.setQuantity(orderItemDto.getQuantity());
            if (orderItem.getProduct() != null) {
                orderItem.setSubtotal(orderItem.getProduct().getPrice() * orderItem.getQuantity());
            }
        }

        Order_Item saved = itemRepository.save(orderItem);
        return OrderItemDto.fromEntity(saved);
    }

    @Override
    public void deleteOrderItem(Long id) {
        if (itemRepository.existsById(id)) {
            itemRepository.deleteById(id);
        } else {
            throw new CustomException("Order item not found with id: " + id);
        }
    }

    @Override
    public PageResponse<OrderItemDto> getOrderItemsByOrder(Long orderId, Pageable pageable) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException("Order not found with id: " + orderId));
        Page<Order_Item> itemPage = itemRepository.findAllByOrder(order, pageable);
        return PageResponse.fromPage(itemPage.map(OrderItemDto::fromEntity));
    }

    @Override
    public PageResponse<OrderItemDto> getAllOrderItems(Pageable pageable) {
        Page<Order_Item> itemPage = itemRepository.findAll(pageable);
        return PageResponse.fromPage(itemPage.map(OrderItemDto::fromEntity));
    }
}
