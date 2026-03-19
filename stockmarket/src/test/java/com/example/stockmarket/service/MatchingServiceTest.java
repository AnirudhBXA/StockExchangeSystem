package com.example.stockmarket.service;

import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.OrderBook;
import com.example.stockmarket.entity.StockMarket;
import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderStatus;
import com.example.stockmarket.enums.OrderType;
import com.example.stockmarket.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchingServiceTest {

    @Mock
    private StockMarket stockMarket;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private TradeService tradeService;

    @InjectMocks
    private MatchingService matchingService;

    private OrderBook orderBook;
    private Map<String, OrderBook> orderBooks;

    @BeforeEach
    void setUp() {
        orderBook = new OrderBook("AAPL");
        orderBooks = new HashMap<>();
        orderBooks.put("AAPL", orderBook);

        when(stockMarket.getOrderBooks()).thenReturn(orderBooks);
    }

    @Test
    void shouldFillMarketBuyOrderWhenMatchingSellOrderExists() {
        Order marketBuy = createOrder(
                "AAPL", Action.BUY, OrderType.MARKET,
                10, 10, 0.0, LocalDateTime.now()
        );

        Order sellOrder = createOrder(
                "AAPL", Action.SELL, OrderType.LIMIT,
                10, 10, 150.0, LocalDateTime.now().minusMinutes(1)
        );

        orderBook.getSellOrders().offer(sellOrder);

        matchingService.processOrder(marketBuy);

        assertEquals(0, marketBuy.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, marketBuy.getStatus());

        assertEquals(0, sellOrder.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, sellOrder.getStatus());

        assertTrue(orderBook.getSellOrders().isEmpty());

        verify(tradeService).executeTrade(marketBuy, sellOrder, 10, 150.0);
        verify(orderRepository).save(sellOrder);
        verify(orderRepository).save(marketBuy);
    }

    @Test
    void shouldPartiallyFillMarketBuyOrderWhenSellQuantityIsLess() {
        Order marketBuy = createOrder(
                "AAPL", Action.BUY, OrderType.MARKET,
                10, 10, 0.0, LocalDateTime.now()
        );

        Order sellOrder = createOrder(
                "AAPL", Action.SELL, OrderType.LIMIT,
                4, 4, 150.0, LocalDateTime.now().minusMinutes(1)
        );

        orderBook.getSellOrders().offer(sellOrder);

        matchingService.processOrder(marketBuy);

        assertEquals(6, marketBuy.getRemainingQuantity());
        assertEquals(OrderStatus.PARTIALLY_FILLED, marketBuy.getStatus());

        assertEquals(0, sellOrder.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, sellOrder.getStatus());

        assertTrue(orderBook.getSellOrders().isEmpty());

        verify(tradeService).executeTrade(marketBuy, sellOrder, 4, 150.0);
        verify(orderRepository).save(sellOrder);
        verify(orderRepository).save(marketBuy);
    }

    @Test
    void shouldCancelMarketBuyOrderWhenNoSellOrdersExist() {
        Order marketBuy = createOrder(
                "AAPL", Action.BUY, OrderType.MARKET,
                10, 10, 0.0, LocalDateTime.now()
        );

        matchingService.processOrder(marketBuy);

        assertEquals(10, marketBuy.getRemainingQuantity());
        assertEquals(OrderStatus.CANCELLED, marketBuy.getStatus());

        verify(tradeService, never()).executeTrade(any(), any(), anyInt(), anyDouble());
        verify(orderRepository).save(marketBuy);
    }

    @Test
    void shouldFillMarketSellOrderWhenMatchingBuyOrderExists() {
        Order marketSell = createOrder(
                "AAPL", Action.SELL, OrderType.MARKET,
                5, 5, 0.0, LocalDateTime.now()
        );

        Order buyOrder = createOrder(
                "AAPL", Action.BUY, OrderType.LIMIT,
                5, 5, 200.0, LocalDateTime.now().minusMinutes(1)
        );

        orderBook.getBuyOrders().offer(buyOrder);

        matchingService.processOrder(marketSell);

        assertEquals(0, marketSell.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, marketSell.getStatus());

        assertEquals(0, buyOrder.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, buyOrder.getStatus());

        assertTrue(orderBook.getBuyOrders().isEmpty());

        verify(tradeService).executeTrade(buyOrder, marketSell, 5, 200.0);
        verify(orderRepository).save(buyOrder);
        verify(orderRepository).save(marketSell);
    }

    @Test
    void shouldAddLimitBuyOrderToBookWhenNoMatchingSellOrderExists() {
        Order limitBuy = createOrder(
                "AAPL", Action.BUY, OrderType.LIMIT,
                10, 10, 100.0, LocalDateTime.now()
        );

        matchingService.processOrder(limitBuy);

        assertEquals(1, orderBook.getBuyOrders().size());
        assertSame(limitBuy, orderBook.getBuyOrders().peek());

        assertEquals(10, limitBuy.getRemainingQuantity());
        assertNull(limitBuy.getStatus());

        verify(tradeService, never()).executeTrade(any(), any(), anyInt(), anyDouble());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldMatchLimitOrdersWhenPricesAllow() {
        Order existingSell = createOrder(
                "AAPL", Action.SELL, OrderType.LIMIT,
                5, 5, 100.0, LocalDateTime.now().minusMinutes(2)
        );

        Order incomingBuy = createOrder(
                "AAPL", Action.BUY, OrderType.LIMIT,
                5, 5, 110.0, LocalDateTime.now()
        );

        orderBook.getSellOrders().offer(existingSell);

        matchingService.processOrder(incomingBuy);

        assertEquals(0, incomingBuy.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, incomingBuy.getStatus());

        assertEquals(0, existingSell.getRemainingQuantity());
        assertEquals(OrderStatus.FILLED, existingSell.getStatus());

        assertTrue(orderBook.getBuyOrders().isEmpty());
        assertTrue(orderBook.getSellOrders().isEmpty());

        verify(tradeService).executeTrade(incomingBuy, existingSell, 5, 100.0);
        verify(orderRepository).save(incomingBuy);
        verify(orderRepository).save(existingSell);
    }

    @Test
    void shouldKeepLimitOrdersOpenWhenPricesDoNotMatch() {
        Order existingSell = createOrder(
                "AAPL", Action.SELL, OrderType.LIMIT,
                5, 5, 120.0, LocalDateTime.now().minusMinutes(2)
        );

        Order incomingBuy = createOrder(
                "AAPL", Action.BUY, OrderType.LIMIT,
                5, 5, 100.0, LocalDateTime.now()
        );

        orderBook.getSellOrders().offer(existingSell);

        matchingService.processOrder(incomingBuy);

        assertEquals(5, incomingBuy.getRemainingQuantity());
        assertTrue(orderBook.getBuyOrders().contains(incomingBuy));
        assertTrue(orderBook.getSellOrders().contains(existingSell));

        verify(tradeService, never()).executeTrade(any(), any(), anyInt(), anyDouble());
        verify(orderRepository, never()).save(any());
    }

    private Order createOrder(
            String stockSymbol,
            Action action,
            OrderType orderType,
            int quantity,
            int remainingQuantity,
            double priceLimit,
            LocalDateTime createdAt
    ) {
        Order order = new Order();
        order.setStockSymbol(stockSymbol);
        order.setAction(action);
        order.setOrderType(orderType);
        order.setQuantity(quantity);
        order.setRemainingQuantity(remainingQuantity);
        order.setPriceLimit(priceLimit);
        order.setCreatedAt(createdAt);
        return order;
    }
}