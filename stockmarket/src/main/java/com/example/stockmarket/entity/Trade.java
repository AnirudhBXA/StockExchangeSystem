package com.example.stockmarket.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long tradeId;

    @ManyToOne
    private Order buyOrder;
    @ManyToOne
    private Order sellOrder;

//    @ManyToOne
//    private Stock stock;
    private String stockSymbol;

    private int quantity;
    private double price;

    @ManyToOne
    private User buyer;
    @ManyToOne
    private User seller;

    private LocalDateTime tradedAt;

}
