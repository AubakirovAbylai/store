package com.opencode.store.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ItemForm {

    @NotBlank(message = "Название товара обязательно")
    @Size(max = 120, message = "Название не должно превышать 120 символов")
    private String name;

    private Long categoryId;

    @Size(max = 120, message = "Поставщик не должен превышать 120 символов")
    private String supplier;

    @Size(max = 64, message = "Штрихкод не должен превышать 64 символа")
    private String barcode;

    @Size(max = 10, message = "Единица измерения не должна превышать 10 символов")
    private String unit;

    @Size(max = 500, message = "Заметка не должна превышать 500 символов")
    private String notes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
