package com.example.stockmarket.dtos;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StockDTO {
    private String symbol;
    private String companyName;

    private volatile double lastTradedPrice;
    private double previousClosePrice;

    private double dayHigh;
    private double dayLow;
}