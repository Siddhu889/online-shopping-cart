package com.onlineshopping.backend.dto;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardResponse {

    private DashboardSummaryResponse summary;
    private List<AdminOrderResponse> recentOrders = new ArrayList<>();
    private List<ProductResponse> lowStockProducts = new ArrayList<>();

    public DashboardSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(DashboardSummaryResponse summary) {
        this.summary = summary;
    }

    public List<AdminOrderResponse> getRecentOrders() {
        return recentOrders;
    }

    public void setRecentOrders(List<AdminOrderResponse> recentOrders) {
        this.recentOrders = recentOrders;
    }

    public List<ProductResponse> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<ProductResponse> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }
}