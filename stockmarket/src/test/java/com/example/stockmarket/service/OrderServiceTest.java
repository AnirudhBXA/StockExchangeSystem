package com.example.stockmarket.service;


import com.example.stockmarket.customExceptions.FailedToPlaceTheOrderException;
import com.example.stockmarket.dtos.PlaceOrderRequest;
import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import com.example.stockmarket.repository.OrderRepository;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private MatchingService matchingService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldPlaceBuyOrderWhenBalanceIsSufficient() {
        User user = new User();
        user.setUsername("anirudh");
        user.setBalance(5000.0);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.BUY);
        request.setStockSymbol("AAPL");
        request.setQuantity(10);
        request.setPrice(100.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.placeOrder(request, "anirudh");

        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals("AAPL", result.getStockSymbol());
        assertEquals(10, result.getQuantity());
        assertEquals(10, result.getRemainingQuantity());
        assertEquals(100.0, result.getPriceLimit());
        assertEquals(Action.BUY, result.getAction());
        assertEquals(OrderStatus.OPEN, result.getStatus());
        assertNotNull(result.getCreatedAt());

        assertEquals(4000.0, user.getBalance());

        verify(orderRepository).save(any(Order.class));
        verify(matchingService).processOrder(result);
    }

    @Test
    void shouldThrowExceptionWhenBuyBalanceIsInsufficient() {
        User user = new User();
        user.setUsername("anirudh");
        user.setBalance(500.0);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.BUY);
        request.setStockSymbol("AAPL");
        request.setQuantity(10);
        request.setPrice(100.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));

        FailedToPlaceTheOrderException exception = assertThrows(
                FailedToPlaceTheOrderException.class,
                () -> orderService.placeOrder(request, "anirudh")
        );

        assertEquals("Insufficient balance to buy", exception.getMessage());
        assertEquals(500.0, user.getBalance());

        verify(orderRepository, never()).save(any());
        verify(matchingService, never()).processOrder(any());
    }

    @Test
    void shouldPlaceSellOrderWhenHoldingsAreSufficient() {
        Portfolio portfolio = new Portfolio();
        portfolio.setHoldings(new HashMap<>());
        portfolio.getHoldings().put("AAPL", 20);

        User user = new User();
        user.setUsername("anirudh");
        user.setPortfolio(portfolio);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.SELL);
        request.setStockSymbol("AAPL");
        request.setQuantity(5);
        request.setPrice(150.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.placeOrder(request, "anirudh");

        assertNotNull(result);
        assertEquals(Action.SELL, result.getAction());
        assertEquals("AAPL", result.getStockSymbol());
        assertEquals(5, result.getQuantity());
        assertEquals(5, result.getRemainingQuantity());
        assertEquals(150.0, result.getPriceLimit());
        assertEquals(OrderStatus.OPEN, result.getStatus());

        assertEquals(15, user.getPortfolio().getHoldings().get("AAPL"));

        verify(orderRepository).save(any(Order.class));
        verify(matchingService).processOrder(result);
    }

    @Test
    void shouldThrowExceptionWhenSellHoldingsAreInsufficient() {
        Portfolio portfolio = new Portfolio();
        portfolio.setHoldings(new HashMap<>());
        portfolio.getHoldings().put("AAPL", 2);

        User user = new User();
        user.setUsername("anirudh");
        user.setPortfolio(portfolio);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.SELL);
        request.setStockSymbol("AAPL");
        request.setQuantity(5);
        request.setPrice(150.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));

        FailedToPlaceTheOrderException exception = assertThrows(
                FailedToPlaceTheOrderException.class,
                () -> orderService.placeOrder(request, "anirudh")
        );

        assertEquals("Not enough shares to sell", exception.getMessage());
        assertEquals(2, user.getPortfolio().getHoldings().get("AAPL"));

        verify(orderRepository, never()).save(any());
        verify(matchingService, never()).processOrder(any());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundWhilePlacingOrder() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.BUY);
        request.setStockSymbol("AAPL");
        request.setQuantity(5);
        request.setPrice(100.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.placeOrder(request, "anirudh")
        );

        assertEquals("User not found", exception.getMessage());

        verify(orderRepository, never()).save(any());
        verify(matchingService, never()).processOrder(any());
    }

    @Test
    void shouldCreateOrderWithCorrectFields() {
        User user = new User();
        user.setUsername("anirudh");
        user.setBalance(10000.0);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.BUY);
        request.setStockSymbol("TSLA");
        request.setQuantity(3);
        request.setPrice(250.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.placeOrder(request, "anirudh");

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();

        assertEquals(user, savedOrder.getUser());
        assertEquals("TSLA", savedOrder.getStockSymbol());
        assertEquals(3, savedOrder.getQuantity());
        assertEquals(3, savedOrder.getRemainingQuantity());
        assertEquals(250.0, savedOrder.getPriceLimit());
        assertEquals(Action.BUY, savedOrder.getAction());
        assertEquals(OrderStatus.OPEN, savedOrder.getStatus());
        assertNotNull(savedOrder.getCreatedAt());
    }

    @Test
    void shouldCancelOrderWhenStatusIsOpen() {
        Order order = new Order();
        order.setStatus(OrderStatus.OPEN);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.cancelOrder(1L);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shouldThrowExceptionWhenCancellingNonOpenOrder() {
        Order order = new Order();
        order.setStatus(OrderStatus.FILLED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.cancelOrder(1L)
        );

        assertEquals("Cannot cancel order", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderToCancelIsNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> orderService.cancelOrder(1L));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenSellingStockNotPresentInPortfolio() {
        Portfolio portfolio = new Portfolio();
        portfolio.setHoldings(new HashMap<>());

        User user = new User();
        user.setUsername("anirudh");
        user.setPortfolio(portfolio);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setAction(Action.SELL);
        request.setStockSymbol("AAPL");
        request.setQuantity(5);
        request.setPrice(150.0);

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));

        assertThrows(NullPointerException.class, () -> orderService.placeOrder(request, "anirudh"));

        verify(orderRepository, never()).save(any());
        verify(matchingService, never()).processOrder(any());
    }
}
