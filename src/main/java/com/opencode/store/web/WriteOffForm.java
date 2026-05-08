package com.opencode.store.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class WriteOffForm {

    @NotNull(message = "Дата списания обязательна")
    private LocalDate writtenOffOn;

    @NotNull(message = "Товар обязателен")
    private Long itemId;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество должно быть не менее 1")
    private Integer quantity;

    @NotBlank(message = "Причина обязательна")
    @Size(max = 80, message = "Причина не должна превышать 80 символов")
    private String reason;

    @Size(max = 500, message = "Комментарий не должен превышать 500 символов")
    private String comment;

    public LocalDate getWrittenOffOn() {
        return writtenOffOn;
    }

    public void setWrittenOffOn(LocalDate writtenOffOn) {
        this.writtenOffOn = writtenOffOn;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
