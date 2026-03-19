package com.example.stockmarket.service;

import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockWebSocketService stockWebSocketService;

    public void addNewStock(Stock stock) {
        stockRepository.save(stock);
    }

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }
}
