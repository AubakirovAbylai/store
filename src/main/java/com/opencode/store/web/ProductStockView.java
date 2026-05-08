package com.opencode.store.web;

import com.opencode.store.entity.Item;

public record ProductStockView(
        Item item,
        int currentStock,
        Integer lastPurchasePrice,
        Integer lastMarkupPercentage,
        Integer currentSalePrice,
        int stockValue
) {
}
