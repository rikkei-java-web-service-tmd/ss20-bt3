package com.rk.bt3.service;

import com.rk.bt3.dto.OrderSummaryDTO;
import com.rk.bt3.model.OrderItem;
import com.rk.bt3.model.PurchaseOrder;
import com.rk.bt3.repository.PurchaseOrderRepository;
import com.rk.bt3.repository.AppUserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final PurchaseOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    public OrderService(PurchaseOrderRepository orderRepository, AppUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public OrderSummaryDTO getMyOrderSummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        var user = userRepository.findByUsername(username).orElseThrow();

        List<PurchaseOrder> orders = orderRepository.findAllByUserIdWithItems(user.getId());

        // Filter completed orders
        double totalSpent = orders.stream()
                .filter(o -> o.getStatus() != null && o.getStatus().name().equals("COMPLETED"))
                .flatMap(o -> o.getItems().stream())
                .mapToDouble(i -> i.getQuantity() * i.getUnitPrice())
                .sum();

        List<String> purchased = orders.stream()
                .filter(o -> o.getStatus() != null && o.getStatus().name().equals("COMPLETED"))
                .flatMap(o -> o.getItems().stream())
                .map(OrderItem::getProduct)
                .filter(p -> p != null)
                .map(p -> p.getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchased);
    }
}

