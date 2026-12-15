package com.app.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.app.entities.Order;
import com.app.entities.Order_Item;

public interface OrderItemRepository extends JpaRepository<Order_Item, Long> {

    Page<Order_Item> findAllByOrder(Order order, Pageable pageable);

}
