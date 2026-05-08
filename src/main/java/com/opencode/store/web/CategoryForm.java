package com.opencode.store.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryForm {

    @NotBlank(message = "Название категории обязательно")
    @Size(max = 80, message = "Название категории не должно превышать 80 символов")
    private String name;

    @Size(max = 200, message = "Описание не должно превышать 200 символов")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}