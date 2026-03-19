package com.example.stockmarket.controller;

import com.example.stockmarket.dtos.AddBalanceRequest;
import com.example.stockmarket.dtos.CreateUserRequest;
import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.Trade;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public User createUser(@RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/{userId}")
    public User getUser(@PathVariable Long userId) {
        return userService.getUser(userId);
    }

    @PostMapping("/{userId}/balance")
    public User addBalance(@PathVariable Long userId,
                           @RequestBody AddBalanceRequest request) {

        return userService.addBalance(userId, request.getAmount());
    }

    @GetMapping("/{userId}/portfolio")
    public Portfolio getPortfolio(@PathVariable Long userId) {
        return userService.getPortfolio(userId);
    }

    @GetMapping("/trades")
    public List<Trade> getUserTrades(Authentication authentication) {
        String username = authentication.getName();
        return userService.getUserTrades(username);
    }
}
