package com.example.stockmarket.controller;

import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.TradeRepository;
import com.example.stockmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class ProtfolioController {

    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @PostMapping
    public void createPortfolio(@RequestBody Portfolio portfolio, Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow( () -> new RuntimeException("sfsfs"));

        portfolioRepository.save(portfolio);

        user.setPortfolio(portfolio);
        userRepository.save(user);

    }

}
