package com.example.stockmarket.service;

import com.example.stockmarket.entity.Stock;
import com.example.stockmarket.repository.StockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockWebSocketService stockWebSocketService;

    @InjectMocks
    private StockService stockService;

    @Test
    void shouldSaveStockWhenAddingNewStock() {
        Stock stock = new Stock();

        stockService.addNewStock(stock);

        verify(stockRepository).save(stock);
    }

    @Test
    void shouldPassSameStockObjectToRepositoryWhenAddingNewStock() {
        Stock stock = new Stock();

        stockService.addNewStock(stock);

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockRepository).save(stockCaptor.capture());

        Stock savedStock = stockCaptor.getValue();
        assertSame(stock, savedStock);
    }

    @Test
    void shouldPropagateExceptionWhenSavingStockFails() {
        Stock stock = new Stock();

        when(stockRepository.save(stock)).thenThrow(new RuntimeException("Database save failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> stockService.addNewStock(stock)
        );

        assertEquals("Database save failed", exception.getMessage());
        verify(stockRepository).save(stock);
    }

    @Test
    void shouldNotInteractWithWebSocketServiceWhenAddingNewStock() {
        Stock stock = new Stock();

        stockService.addNewStock(stock);

        verifyNoInteractions(stockWebSocketService);
    }

    @Test
    void shouldReturnAllStocks() {
        Stock stock1 = new Stock();
        Stock stock2 = new Stock();

        List<Stock> stocks = List.of(stock1, stock2);

        when(stockRepository.findAll()).thenReturn(stocks);

        List<Stock> result = stockService.getAllStocks();

        assertEquals(2, result.size());
        assertSame(stock1, result.get(0));
        assertSame(stock2, result.get(1));
        verify(stockRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoStocksExist() {
        when(stockRepository.findAll()).thenReturn(List.of());

        List<Stock> result = stockService.getAllStocks();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(stockRepository).findAll();
    }

    @Test
    void shouldCallFindAllOnceWhenGettingAllStocks() {
        when(stockRepository.findAll()).thenReturn(List.of());

        stockService.getAllStocks();

        verify(stockRepository, times(1)).findAll();
    }

    @Test
    void shouldNotInteractWithWebSocketServiceWhenGettingAllStocks() {
        when(stockRepository.findAll()).thenReturn(List.of());

        stockService.getAllStocks();

        verifyNoInteractions(stockWebSocketService);
    }

    @Test
    void shouldPropagateExceptionWhenGettingAllStocksFails() {
        when(stockRepository.findAll()).thenThrow(new RuntimeException("Database fetch failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> stockService.getAllStocks()
        );

        assertEquals("Database fetch failed", exception.getMessage());
        verify(stockRepository).findAll();
    }
}