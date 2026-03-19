package com.example.stockmarket.repository;

import com.example.stockmarket.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    List<Trade> findByBuyer_UserIdOrSeller_UserId(Long buyerId, Long sellerId);
}
