package com.example.stockmarket.service;

import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.OrderBook;
import com.example.stockmarket.entity.StockMarket;
import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import com.example.stockmarket.enums.OrderType;
import com.example.stockmarket.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final StockMarket stockMarket;
    private final OrderRepository orderRepository;
    private final TradeService tradeService;

    @Transactional
    public void processOrder(Order order) {
        OrderBook orderBook = stockMarket.getOrderBooks().get(order.getStockSymbol());

        orderBook.getLock().lock();
        try {

            if(order.getOrderType().equals(OrderType.MARKET)){
                makeSpotTrade(orderBook, order);
            } else if(order.getOrderType().equals(OrderType.LIMIT)){
                addOrderToBook(orderBook, order);
                match(orderBook);
            }
        } finally {
            orderBook.getLock().unlock();
        }
    }

    public void makeSpotTrade(OrderBook orderBook, Order order){

        if(order.getAction().equals(Action.BUY)){
            while(!orderBook.getSellOrders().isEmpty() && order.getRemainingQuantity()>0){
                Order sellOrder = orderBook.getSellOrders().peek();

                int tradedQuantity = Math.min(
                        order.getRemainingQuantity(),
                        sellOrder.getRemainingQuantity()
                );

                double executionPrice = sellOrder.getPriceLimit();

                tradeService.executeTrade(order, sellOrder, tradedQuantity, executionPrice);

                order.setRemainingQuantity(order.getRemainingQuantity() - tradedQuantity);
                sellOrder.setRemainingQuantity(sellOrder.getRemainingQuantity() - tradedQuantity);

                updateOrderStatus(order);
                updateOrderStatus(sellOrder);

//                orderRepository.save(order);
                orderRepository.save(sellOrder);

                if (sellOrder.getRemainingQuantity() == 0) {
                    orderBook.getSellOrders().poll();
                }

            }
        } else if(order.getAction().equals(Action.SELL)){
            while(!orderBook.getBuyOrders().isEmpty() && order.getRemainingQuantity()>0){
                Order buyOrder = orderBook.getBuyOrders().peek();

                int tradedQuantity = Math.min(
                        order.getRemainingQuantity(),
                        buyOrder.getRemainingQuantity()
                );

                double executionPrice = buyOrder.getPriceLimit();

                tradeService.executeTrade(buyOrder, order, tradedQuantity, executionPrice);

                order.setRemainingQuantity(order.getRemainingQuantity() - tradedQuantity);
                buyOrder.setRemainingQuantity(buyOrder.getRemainingQuantity() - tradedQuantity);

                updateOrderStatus(order);
                updateOrderStatus(buyOrder);

//                orderRepository.save(order);
                orderRepository.save(buyOrder);

                if (buyOrder.getRemainingQuantity() == 0) {
                    orderBook.getBuyOrders().poll();
                }

            }
        }

        if (order.getRemainingQuantity() == 0) {
            order.setStatus(OrderStatus.FILLED);
        } else if (order.getRemainingQuantity() < order.getQuantity()) {
            order.setStatus(OrderStatus.PARTIALLY_FILLED);
        } else {
            order.setStatus(OrderStatus.CANCELLED);
        }

        orderRepository.save(order);
    }

    private void addOrderToBook(OrderBook orderBook, Order order) {
        if (order.getAction() == Action.BUY) {
            orderBook.getBuyOrders().offer(order);
        } else {
            orderBook.getSellOrders().offer(order);
        }
    }

    private void match(OrderBook orderBook) {
        while (!orderBook.getBuyOrders().isEmpty() && !orderBook.getSellOrders().isEmpty()) {
            Order buyOrder = orderBook.getBuyOrders().peek();
            Order sellOrder = orderBook.getSellOrders().peek();

            if (!isMatchPossible(buyOrder, sellOrder)) {
                break;
            }

            int tradedQuantity = Math.min(
                    buyOrder.getRemainingQuantity(),
                    sellOrder.getRemainingQuantity()
            );

            double executionPrice = determineExecutionPrice(buyOrder, sellOrder);

            tradeService.executeTrade(buyOrder, sellOrder, tradedQuantity, executionPrice);

            buyOrder.setRemainingQuantity(buyOrder.getRemainingQuantity() - tradedQuantity);
            sellOrder.setRemainingQuantity(sellOrder.getRemainingQuantity() - tradedQuantity);

            updateOrderStatus(buyOrder);
            updateOrderStatus(sellOrder);

            orderRepository.save(buyOrder);
            orderRepository.save(sellOrder);

            if (buyOrder.getRemainingQuantity() == 0) {
                orderBook.getBuyOrders().poll();
            }

            if (sellOrder.getRemainingQuantity() == 0) {
                orderBook.getSellOrders().poll();
            }
        }
    }

    private boolean isMatchPossible(Order buyOrder, Order sellOrder) {
        return buyOrder.getPriceLimit() >= sellOrder.getPriceLimit();
    }

    private double determineExecutionPrice(Order buyOrder, Order sellOrder) {
        return sellOrder.getCreatedAt().isBefore(buyOrder.getCreatedAt())
                ? sellOrder.getPriceLimit()
                : buyOrder.getPriceLimit();
    }

    private void updateOrderStatus(Order order) {
        if (order.getRemainingQuantity() == 0) {
            order.setStatus(OrderStatus.FILLED);
        } else if (order.getRemainingQuantity() < order.getQuantity()) {
            order.setStatus(OrderStatus.PARTIALLY_FILLED);
        } else {
            order.setStatus(OrderStatus.OPEN);
        }
    }
}