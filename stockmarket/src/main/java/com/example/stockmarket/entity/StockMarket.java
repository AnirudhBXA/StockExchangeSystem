package com.example.stockmarket.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class StockMarket {

    private volatile boolean isMarketOpen;

    private LocalTime openTime;
    private LocalTime closeTime;

    private Map<String, Stock> stocks;

    private Map<String, OrderBook> orderBooks;

    private List<Trade> tradesHistory;
}
