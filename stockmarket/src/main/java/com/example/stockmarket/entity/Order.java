package com.example.stockmarket.entity;


import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import com.example.stockmarket.enums.OrderType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

@Entity(name = "trade_order")
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long orderId;

    @ManyToOne
    private User user;

    private String stockSymbol;

    private OrderType orderType;
    private Action action;

    private int quantity;

    private double priceLimit;

    private int remainingQuantity;

    private OrderStatus status;

    private LocalDateTime createdAt;
}