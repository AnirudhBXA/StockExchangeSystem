package com.example.stockmarket.service;


import com.example.stockmarket.dtos.StockDTO;
import com.example.stockmarket.entity.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendStockUpdates(List<Stock> stocks) {
        messagingTemplate.convertAndSend("/topic/stocks", stocks);
    }

//    public void sendSingleStockUpdate(StockDTO stock) {
//        messagingTemplate.convertAndSend("/topic/stocks", stock);
//    }
}