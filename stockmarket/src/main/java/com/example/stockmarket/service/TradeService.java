package com.example.stockmarket.service;

import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.entity.Trade;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.StockRepository;
import com.example.stockmarket.repository.TradeRepository;
import com.example.stockmarket.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final PortfolioService portfolioService;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;

    @Transactional
    public void executeTrade(Order buy, Order sell, int quantity, double executionPrice) {

//        double price = sell.getPriceLimit();

        portfolioService.addStock(
                buy.getUser().getUserId(),
                buy.getStockSymbol(),
                quantity
        );

        User seller = (sell.getUser());

        seller.setBalance(
                seller.getBalance() + executionPrice * quantity
        );

        Trade trade = new Trade();

        trade.setBuyOrder(buy);
        trade.setSellOrder(sell);
        trade.setStockSymbol(buy.getStockSymbol());
        trade.setQuantity(quantity);
        trade.setPrice(executionPrice);
        trade.setTradedAt(LocalDateTime.now());
        trade.setSeller(sell.getUser());
        trade.setBuyer(buy.getUser());

        tradeRepository.save(trade);

        Stock stock = stockRepository.findById(buy.getStockSymbol())
                .orElseThrow();

        stock.setLastTradedPrice(executionPrice);
    }


}
