package com.pluralsight.northwind_traders_springboot.service;

import org.springframework.stereotype.Service;

@Service
public interface DiscountService {
    String getName();

    double getPercentage();
}
