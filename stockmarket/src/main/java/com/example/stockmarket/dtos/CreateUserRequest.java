package com.example.stockmarket.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {

    private String username;
    private double initialBalance;
    private String email;
    private String password;

}
