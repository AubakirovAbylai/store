package com.opencode.store.web;

public record DashboardStats(
        int totalItems,
        int lowStockCount,
        int inventoryValue,
        int salesRevenue,
        int weeklyPurchaseTotal,
        int previousMonthPurchaseTotal
) {
}