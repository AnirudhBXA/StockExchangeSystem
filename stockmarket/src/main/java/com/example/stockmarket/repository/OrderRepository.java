package com.example.stockmarket.repository;

import com.example.stockmarket.entity.Order;
import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatusIn(List<OrderStatus> statuses);
}
