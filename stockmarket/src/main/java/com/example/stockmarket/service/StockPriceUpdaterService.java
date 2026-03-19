package com.example.stockmarket.service;


import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class StockPriceUpdaterService {

    private final StockRepository stockRepository;
    private final StockWebSocketService stockWebSocketService;

    @Scheduled(fixedRate = 5000)
    @Transactional
    public void updateStockPricesEveryFiveSeconds() {
        List<Stock> stocks = stockRepository.findAll();

        if (stocks.isEmpty()) {
            return;
        }

        for (Stock stock : stocks) {
            double oldPrice = stock.getLastTradedPrice();

            if (oldPrice <= 0) {
                continue;
            }

            // random percentage between -2% and +2%
            double percentageChange = ThreadLocalRandom.current().nextDouble(-0.02, 0.02);

            double newPrice = oldPrice + (oldPrice * percentageChange);

            newPrice = Math.max(newPrice, 1.0);

            newPrice = Math.round(newPrice * 100.0) / 100.0;

            stock.setLastTradedPrice(newPrice);

            stock.setDayHigh(Math.max(stock.getDayHigh(), newPrice));
            stock.setDayLow(Math.min(stock.getDayLow(), newPrice));
        }

        stockRepository.saveAll(stocks);

        stockWebSocketService.sendStockUpdates(stocks);
    }
}