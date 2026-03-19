package com.example.stockmarket.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

@Entity
@Getter
@Setter
public class Stock {

    @Id
    private String symbol;
    private String companyName;

    private volatile double lastTradedPrice;
    private double previousClosePrice;

    private double dayHigh;
    private double dayLow;

    private long totalVolume;

    @LastModifiedDate
    private LocalDateTime lastUpdated;
}
