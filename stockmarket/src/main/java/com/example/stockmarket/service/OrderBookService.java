package com.example.stockmarket.service;

import com.example.stockmarket.entity.OrderBook;
import com.example.stockmarket.entity.StockMarket;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderBookService {

    private final StockMarket stockMarket;

    public OrderBook getOrCreateOrderBook(String symbol) {
        return stockMarket.getOrderBooks()
                .computeIfAbsent(symbol, OrderBook::new);
    }
}
