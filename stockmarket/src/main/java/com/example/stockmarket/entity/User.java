package com.example.stockmarket.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity(name = "app_user")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId;
    private String username;

    private String email;
    private String password;

    private double balance;
    private double reservedAmount;
//    private double marginMultiplier;

    private double usedMargin;
    private double availableTradingPower;

    @OneToOne
    private Portfolio portfolio;

    @OneToMany(mappedBy = "buyer")
    private List<Trade> buyTrades;

    @OneToMany(mappedBy = "seller")
    private List<Trade> sellTrades;

}
