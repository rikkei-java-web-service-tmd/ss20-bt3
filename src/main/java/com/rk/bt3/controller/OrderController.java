package com.rk.bt3.controller;

import com.rk.bt3.dto.OrderSummaryDTO;
import com.rk.bt3.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryDTO> mySummary() {
        OrderSummaryDTO summary = orderService.getMyOrderSummary();
        return ResponseEntity.ok(summary);
    }
}

