package com.example.stockmarket.controller;

import com.example.stockmarket.dtos.PlaceOrderRequest;
import com.example.stockmarket.entity.Order;
import com.example.stockmarket.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Order placeOrder(@RequestBody PlaceOrderRequest request, Authentication authentication) {
        String username = authentication.getName();
        return orderService.placeOrder(request, username);
    }

//    @DeleteMapping("/{orderId}")
//    public void cancelOrder(@PathVariable Long orderId) {
//        orderService.cancelOrder(orderId);
//    }

//    @GetMapping("/user/{userId}")
//    public List<Order> getUserOrders(@PathVariable Long userId) {
//        return orderService.getUserOrders(userId);
//    }
}
