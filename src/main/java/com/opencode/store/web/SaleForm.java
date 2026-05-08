package com.opencode.store.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SaleForm {

    @NotNull(message = "Дата продажи обязательна")
    private LocalDate soldOn;

    @Size(max = 500, message = "Комментарий не должен превышать 500 символов")
    private String comment;

    private List<SaleItemForm> items = new ArrayList<>();

    public LocalDate getSoldOn() {
        return soldOn;
    }

    public void setSoldOn(LocalDate soldOn) {
        this.soldOn = soldOn;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<SaleItemForm> getItems() {
        return items;
    }

    public void setItems(List<SaleItemForm> items) {
        this.items = items;
    }
}
