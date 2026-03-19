package com.example.stockmarket.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Entity
@Getter
@Setter
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long portfolioId;

    @ElementCollection
    @CollectionTable(
            name = "portfolio_holdings",
            joinColumns = @JoinColumn(name = "portfolio_id")
    )
    @MapKeyColumn(name = "stock_symbol")
    @Column(name = "quantity")
    private Map<String, Integer> holdings;

    @ElementCollection
    @CollectionTable(
            name = "portfolio_reservedStocks",
            joinColumns = @JoinColumn(name = "portfolio_id")
    )
    @MapKeyColumn(name = "stock_symbol")
    @Column(name = "reservedStocks")
    private Map<String, Integer> reservedStocks;

    private double totalInvestment;

}
