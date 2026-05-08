package com.opencode.store.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ReceiptItemForm {

    private Long itemId;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество должно быть не менее 1")
    private Integer quantity;

    @NotNull(message = "Цена закупки обязательна")
    @Min(value = 0, message = "Цена закупки должна быть не менее 0")
    private Integer purchasePrice;

    private Integer markupPercentage = 0;

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(Integer purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public Integer getMarkupPercentage() {
        return markupPercentage;
    }

    public void setMarkupPercentage(Integer markupPercentage) {
        this.markupPercentage = markupPercentage;
    }
}