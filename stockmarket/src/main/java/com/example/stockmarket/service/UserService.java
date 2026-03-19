package com.example.stockmarket.service;

import com.example.stockmarket.dtos.CreateUserRequest;
import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.Trade;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.TradeRepository;
import com.example.stockmarket.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final TradeRepository tradeRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User createUser(CreateUserRequest request) {

        User user = new User();

        user.setUsername(request.getUsername());
        user.setBalance(request.getInitialBalance());
        user.setReservedAmount(0.0);
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        return userRepository.save(user);
    }

    public User getUser(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Portfolio getPortfolio(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found")).getPortfolio();
    }

    public List<Trade> getUserTrades(String username) {

        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

        return tradeRepository
                .findByBuyer_UserIdOrSeller_UserId(user.getUserId(), user.getUserId());
    }

    @Transactional
    public User addBalance(Long userId, double amount) {

        User user = getUser(userId);

        user.setBalance(user.getBalance() + amount);

        return userRepository.save(user);
    }
}
