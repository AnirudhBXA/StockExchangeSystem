package com.example.stockmarket.controller;

import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.service.StockService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/all")
    public List<Stock> getAllStocks() {
        return stockService.getAllStocks();
    }

    @PostMapping("/add")
    public ResponseEntity<?> addStock(@RequestBody Stock stock) {
        stockService.addNewStock(stock);
        return ResponseEntity.ok().build();
    }

}
