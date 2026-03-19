package com.example.stockmarket.entity;


import lombok.Getter;
import lombok.Setter;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantLock;

@Getter
@Setter
public class OrderBook {

    private final String stockSymbol;

    private final PriorityQueue<Order> buyOrders;
    private final PriorityQueue<Order> sellOrders;

    private final ReentrantLock lock = new ReentrantLock();

    public OrderBook(String stockSymbol) {

        this.stockSymbol = stockSymbol;

        this.buyOrders = new PriorityQueue<>(
                (o1, o2) -> Double.compare(o2.getPriceLimit(), o1.getPriceLimit())
        );

        this.sellOrders = new PriorityQueue<>(
                Comparator.comparingDouble(Order::getPriceLimit)
        );
    }

}
