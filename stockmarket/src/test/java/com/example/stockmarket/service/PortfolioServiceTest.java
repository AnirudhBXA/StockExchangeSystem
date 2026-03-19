package com.example.stockmarket.service;


import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PortfolioService portfolioService;

    @Test
    void shouldIncreaseQuantityWhenStockAlreadyExists() {
        Portfolio portfolio = new Portfolio();
        portfolio.setHoldings(new HashMap<>());
        portfolio.getHoldings().put("AAPL", 10);

        User user = new User();
        user.setPortfolio(portfolio);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(portfolioRepository.save(any(Portfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        portfolioService.addStock(1L, "AAPL", 5);

        assertEquals(15, portfolio.getHoldings().get("AAPL"));
        verify(portfolioRepository).save(portfolio);
    }

    @Test
    void shouldAddNewStockWhenItDoesNotExist() {
        Portfolio portfolio = new Portfolio();
        portfolio.setHoldings(new HashMap<>());

        User user = new User();
        user.setPortfolio(portfolio);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(portfolioRepository.save(any(Portfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        portfolioService.addStock(1L, "TSLA", 7);

        assertEquals(7, portfolio.getHoldings().get("TSLA"));
        verify(portfolioRepository).save(portfolio);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> portfolioService.addStock(1L, "AAPL", 5)
        );

        assertEquals("User not found", exception.getMessage());
        verify(portfolioRepository, never()).save(any());
    }

    @Test
    void shouldSaveUpdatedPortfolio() {
        Portfolio portfolio = new Portfolio();
        portfolio.setHoldings(new HashMap<>());

        User user = new User();
        user.setPortfolio(portfolio);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        portfolioService.addStock(1L, "MSFT", 3);

        verify(portfolioRepository).save(portfolio);
    }
}