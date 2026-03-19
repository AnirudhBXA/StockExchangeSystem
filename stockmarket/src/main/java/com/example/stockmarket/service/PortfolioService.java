package com.example.stockmarket.service;

import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addStock(Long userId, String symbol, int qty) {

        User user = userRepository.findById(userId).orElseThrow(()->new RuntimeException("User not found"));

        Portfolio portfolio = user.getPortfolio();

        if(portfolio == null) {
            portfolio = new Portfolio();
            user.setPortfolio(portfolio);
            userRepository.save(user);
        }

        Map<String, Integer> holdings = portfolio.getHoldings();

        if(holdings == null) {
            holdings = new ConcurrentHashMap<>();
        }

        if(holdings.containsKey(symbol)) {
            holdings.put(symbol, holdings.get(symbol) + qty);
        }
        else {
            holdings.put(symbol, qty);
        }
        portfolio.setHoldings(holdings);

        portfolioRepository.save(portfolio);
    }
}