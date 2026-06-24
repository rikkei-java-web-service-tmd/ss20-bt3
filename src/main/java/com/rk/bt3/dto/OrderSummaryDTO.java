package com.rk.bt3.dto;

import java.util.List;

public class OrderSummaryDTO {
    private double totalSpent;
    private List<String> purchasedItems;

    public OrderSummaryDTO() {}

    public OrderSummaryDTO(double totalSpent, List<String> purchasedItems) {
        this.totalSpent = totalSpent;
        this.purchasedItems = purchasedItems;
    }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }

    public List<String> getPurchasedItems() { return purchasedItems; }
    public void setPurchasedItems(List<String> purchasedItems) { this.purchasedItems = purchasedItems; }
}

