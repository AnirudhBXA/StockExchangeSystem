package com.example.stockmarket.helpers;

import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.OrderBook;
import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.entity.StockMarket;
import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import com.example.stockmarket.repository.OrderRepository;
import com.example.stockmarket.repository.StockRepository;
import com.example.stockmarket.service.OrderBookService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderBookInitializer {

    private final OrderRepository orderRepository;
    private final OrderBookService orderBookService;
    private final StockMarket stockMarket;
    private final StockRepository stockRepository;

    @PostConstruct
    public void loadOrderBooks() {

        System.out.println("🚀 Initializing Order Books from DB...");

        List<Stock> stocksList = stockRepository.findAll();

        stockMarket.setStocks(
                stocksList.stream()
                        .collect(
                                Collectors.toMap(
                                        stock -> {
                                            return ((Stock) stock).getSymbol();
                                        },
                                        stock -> {
                                            return ((Stock)stock);
                                        }
                                )
                        )
        );

        List<Order> openOrders = orderRepository.findByStatusIn(
                List.of(OrderStatus.OPEN, OrderStatus.PARTIALLY_FILLED)
        );

        for (Order order : openOrders) {

            OrderBook orderBook = orderBookService
                    .getOrCreateOrderBook(order.getStockSymbol());

            orderBook.getLock().lock();
            try {
                if (order.getAction() == Action.BUY) {
                    orderBook.getBuyOrders().offer(order);
                } else {
                    orderBook.getSellOrders().offer(order);
                }
            } finally {
                orderBook.getLock().unlock();
            }
        }

        Map<String, Stock> stocks = stockMarket.getStocks();

        for(String symbol : stocks.keySet()) {

            OrderBook orderBook = orderBookService
                    .getOrCreateOrderBook(symbol);
        }

        System.out.println("✅ Loaded " + openOrders.size() + " orders into order books");

        System.out.println(stockMarket.getOrderBooks());
    }
}