package com.example.stockmarket.dtos;

import com.example.stockmarket.enums.Action;
import com.example.stockmarket.enums.OrderType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlaceOrderRequest {

    private String stockSymbol;
    private int quantity;
    private double price;
    private String action;
    private String orderType;

}
