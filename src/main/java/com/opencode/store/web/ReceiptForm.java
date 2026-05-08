package com.opencode.store.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReceiptForm {

    private String receiptType = "multiple";

    @NotNull(message = "Дата прихода обязательна")
    private LocalDate receivedOn;

    @Size(max = 500, message = "Комментарий не должен превышать 500 символов")
    private String comment;

    private List<ReceiptItemForm> items = new ArrayList<>();

    public String getReceiptType() {
        return receiptType;
    }

    public void setReceiptType(String receiptType) {
        this.receiptType = receiptType;
    }

    public LocalDate getReceivedOn() {
        return receivedOn;
    }

    public void setReceivedOn(LocalDate receivedOn) {
        this.receivedOn = receivedOn;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<ReceiptItemForm> getItems() {
        return items;
    }

    public void setItems(List<ReceiptItemForm> items) {
        this.items = items;
    }
}