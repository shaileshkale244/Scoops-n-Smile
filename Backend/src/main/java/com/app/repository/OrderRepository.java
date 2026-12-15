package com.app.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.app.entities.Customer;
import com.app.entities.Order;
import com.app.entities.OrderStatus;

public interface OrderRepository extends JpaRepository<Order,Long> {

    Page<Order> findAllByCustomer(Customer customer, Pageable pageable);

    Page<Order> findAllByStatus(OrderStatus status, Pageable pageable);

}
