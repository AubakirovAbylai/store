package com.opencode.store.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class SimpleReceiptForm {

    @NotNull(message = "Дата прихода обязательна")
    private LocalDate receivedOn;

    @NotNull(message = "Товар обязателен")
    private Long itemId;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество должно быть не менее 1")
    private Integer quantity;

    @NotNull(message = "Цена закупки обязательна")
    @Min(value = 1, message = "Цена закупки должна быть не менее 1")
    private Integer purchasePrice;

    @NotNull(message = "Процент наценки обязателен")
    @Min(value = 0, message = "Процент наценки должен быть не менее 0")
    private Integer markupPercentage = 0;

    @Size(max = 500, message = "Комментарий не должен превышать 500 символов")
    private String comment;

    public LocalDate getReceivedOn() {
        return receivedOn;
    }

    public void setReceivedOn(LocalDate receivedOn) {
        this.receivedOn = receivedOn;
    }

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

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}