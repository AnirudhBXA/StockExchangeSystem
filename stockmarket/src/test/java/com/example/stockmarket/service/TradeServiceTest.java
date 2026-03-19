package com.example.stockmarket.service;

import com.example.stockmarket.entity.Order;
import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.entity.Trade;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.StockRepository;
import com.example.stockmarket.repository.TradeRepository;
import com.example.stockmarket.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeServiceTest {

    @Mock
    private TradeRepository tradeRepository;

    @Mock
    private PortfolioService portfolioService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private TradeService tradeService;

    @Test
    void shouldExecuteTradeAndUpdateBuyerSellerTradeAndStock() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setUserId(2L);
        seller.setBalance(1000.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("AAPL");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("AAPL");

        Stock stock = new Stock();
        stock.setSymbol("AAPL");
        stock.setLastTradedPrice(145.0);

        when(stockRepository.findById("AAPL")).thenReturn(Optional.of(stock));
        when(tradeRepository.save(any(Trade.class))).thenAnswer(invocation -> invocation.getArgument(0));

        tradeService.executeTrade(buyOrder, sellOrder, 5, 150.0);

        verify(portfolioService).addStock(1L, "AAPL", 5);
        assertEquals(1750.0, seller.getBalance());

        ArgumentCaptor<Trade> tradeCaptor = ArgumentCaptor.forClass(Trade.class);
        verify(tradeRepository).save(tradeCaptor.capture());

        Trade savedTrade = tradeCaptor.getValue();
        assertEquals(buyOrder, savedTrade.getBuyOrder());
        assertEquals(sellOrder, savedTrade.getSellOrder());
        assertEquals("AAPL", savedTrade.getStockSymbol());
        assertEquals(5, savedTrade.getQuantity());
        assertEquals(150.0, savedTrade.getPrice());
        assertNotNull(savedTrade.getTradedAt());

        verify(stockRepository).findById("AAPL");
        assertEquals(150.0, stock.getLastTradedPrice());
    }

    @Test
    void shouldCallPortfolioServiceWithBuyerDetails() {
        User buyer = new User();
        buyer.setUserId(10L);

        User seller = new User();
        seller.setBalance(500.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("TSLA");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("TSLA");

        Stock stock = new Stock();
        stock.setSymbol("TSLA");

        when(stockRepository.findById("TSLA")).thenReturn(Optional.of(stock));

        tradeService.executeTrade(buyOrder, sellOrder, 3, 220.0);

        verify(portfolioService).addStock(10L, "TSLA", 3);
    }

    @Test
    void shouldIncreaseSellerBalanceByExecutionPriceMultipliedByQuantity() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(100.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("MSFT");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("MSFT");

        Stock stock = new Stock();
        stock.setSymbol("MSFT");

        when(stockRepository.findById("MSFT")).thenReturn(Optional.of(stock));

        tradeService.executeTrade(buyOrder, sellOrder, 4, 50.0);

        assertEquals(300.0, seller.getBalance());
    }

    @Test
    void shouldSaveTradeWithCorrectDetails() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(0.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("NFLX");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("NFLX");

        Stock stock = new Stock();
        stock.setSymbol("NFLX");

        when(stockRepository.findById("NFLX")).thenReturn(Optional.of(stock));

        tradeService.executeTrade(buyOrder, sellOrder, 2, 400.0);

        ArgumentCaptor<Trade> tradeCaptor = ArgumentCaptor.forClass(Trade.class);
        verify(tradeRepository).save(tradeCaptor.capture());

        Trade trade = tradeCaptor.getValue();
        assertSame(buyOrder, trade.getBuyOrder());
        assertSame(sellOrder, trade.getSellOrder());
        assertEquals("NFLX", trade.getStockSymbol());
        assertEquals(2, trade.getQuantity());
        assertEquals(400.0, trade.getPrice());
        assertNotNull(trade.getTradedAt());
    }

    @Test
    void shouldUpdateStockLastTradedPrice() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(100.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("GOOG");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("GOOG");

        Stock stock = new Stock();
        stock.setSymbol("GOOG");
        stock.setLastTradedPrice(90.0);

        when(stockRepository.findById("GOOG")).thenReturn(Optional.of(stock));

        tradeService.executeTrade(buyOrder, sellOrder, 1, 120.0);

        assertEquals(120.0, stock.getLastTradedPrice());
        verify(stockRepository).findById("GOOG");
    }

    @Test
    void shouldThrowExceptionWhenStockIsNotFound() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(500.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("AAPL");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("AAPL");

        when(stockRepository.findById("AAPL")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> tradeService.executeTrade(buyOrder, sellOrder, 5, 150.0)
        );

        assertNotNull(exception);
        verify(portfolioService).addStock(1L, "AAPL", 5);
        verify(tradeRepository).save(any(Trade.class));
        verify(stockRepository).findById("AAPL");
    }

    @Test
    void shouldPropagateExceptionWhenPortfolioUpdateFails() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(500.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("AAPL");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("AAPL");

        doThrow(new RuntimeException("Portfolio update failed"))
                .when(portfolioService).addStock(1L, "AAPL", 5);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> tradeService.executeTrade(buyOrder, sellOrder, 5, 150.0)
        );

        assertEquals("Portfolio update failed", exception.getMessage());
        verify(portfolioService).addStock(1L, "AAPL", 5);
        verify(tradeRepository, never()).save(any());
        verify(stockRepository, never()).findById(any());
        assertEquals(500.0, seller.getBalance());
    }

    @Test
    void shouldPropagateExceptionWhenTradeSaveFails() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(1000.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("AAPL");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("AAPL");

        when(tradeRepository.save(any(Trade.class))).thenThrow(new RuntimeException("Trade save failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> tradeService.executeTrade(buyOrder, sellOrder, 2, 100.0)
        );

        assertEquals("Trade save failed", exception.getMessage());

        verify(portfolioService).addStock(1L, "AAPL", 2);
        verify(tradeRepository).save(any(Trade.class));
        verify(stockRepository, never()).findById(any());

        assertEquals(1200.0, seller.getBalance());
    }

    @Test
    void shouldNotUseUserRepositoryDuringTradeExecution() {
        User buyer = new User();
        buyer.setUserId(1L);

        User seller = new User();
        seller.setBalance(200.0);

        Order buyOrder = new Order();
        buyOrder.setUser(buyer);
        buyOrder.setStockSymbol("IBM");

        Order sellOrder = new Order();
        sellOrder.setUser(seller);
        sellOrder.setStockSymbol("IBM");

        Stock stock = new Stock();
        stock.setSymbol("IBM");

        when(stockRepository.findById("IBM")).thenReturn(Optional.of(stock));

        tradeService.executeTrade(buyOrder, sellOrder, 1, 80.0);

        verifyNoInteractions(userRepository);
    }
}