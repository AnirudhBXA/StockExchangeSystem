package com.example.stockmarket.configuration;

import com.example.stockmarket.entity.StockMarket;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class MarketConfig {

    @Bean
    public StockMarket stockMarket() {
        StockMarket market = new StockMarket();
        market.setMarketOpen(false);
        market.setOpenTime(LocalTime.of(9, 15));
        market.setCloseTime(LocalTime.of(15, 30));
        market.setStocks(new ConcurrentHashMap<>());
        market.setOrderBooks(new ConcurrentHashMap<>());
        market.setTradesHistory(new ArrayList<>());
        return market;
    }
}
