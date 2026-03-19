package com.example.stockmarket.service;

import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class PriceSimulationService {

    private final StockRepository stockRepository;

    private final Random random = new Random();

    @Scheduled(fixedRate = 5000)
    public void updatePrices() {

        List<Stock> stocks = stockRepository.findAll();

        for(Stock stock : stocks) {

            double change = random.nextDouble() * 10 - 5;

            double newPrice = stock.getLastTradedPrice() + change;

            stock.setLastTradedPrice(newPrice);

            stockRepository.save(stock);
        }
    }
}