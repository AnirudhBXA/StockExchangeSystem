package com.example.stockmarket.service;

import com.example.stockmarket.customExceptions.FailedToPlaceTheOrderException;
import com.example.stockmarket.dtos.PlaceOrderRequest;
import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import com.example.stockmarket.enums.OrderType;
import com.example.stockmarket.repository.OrderRepository;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final MatchingService matchingService;


    private void validateBuy(User user, PlaceOrderRequest request) {

        double cost = request.getPrice() * request.getQuantity();

        if(user.getBalance() < cost) {
            throw new FailedToPlaceTheOrderException("Insufficient balance to buy");
        }

        user.setBalance(user.getBalance() - cost);
    }

    private void validateSell(User user, PlaceOrderRequest request) {

        System.out.println(user.getUsername()+ "  "+ user.getBalance());
        Portfolio portfolio = user.getPortfolio();

        if(portfolio.getHoldings().get(request.getStockSymbol()) < request.getQuantity()) {
            throw new FailedToPlaceTheOrderException("Not enough shares to sell");
        }

        portfolio.getHoldings().put(request.getStockSymbol(),
                portfolio.getHoldings().get(request.getStockSymbol()) - request.getQuantity()
        );
    }

    @Transactional
    public Order placeOrder(PlaceOrderRequest request, String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (Action.valueOf(request.getAction()) == Action.BUY) {
            validateBuy(user, request);
        } else {
            validateSell(user, request);
        }

        Order order = new Order();
        order.setUser(user);
        order.setStockSymbol(request.getStockSymbol());
        order.setQuantity(request.getQuantity());
        order.setRemainingQuantity(request.getQuantity());
        order.setPriceLimit(request.getPrice());
        order.setAction(Action.valueOf(request.getAction()));
        order.setOrderType(OrderType.valueOf(request.getOrderType()));
        order.setStatus(OrderStatus.OPEN);
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        matchingService.processOrder(savedOrder);

        return savedOrder;
    }


    @Transactional
    public void cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        if(order.getStatus() != OrderStatus.OPEN)
            throw new RuntimeException("Cannot cancel order");

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);
    }
}
