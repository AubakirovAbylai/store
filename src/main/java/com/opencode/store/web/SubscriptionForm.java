package com.opencode.store.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class SubscriptionForm {

    @NotBlank(message = "Название магазина обязательно")
    @Size(max = 120, message = "Название магазина не должно превышать 120 символов")
    private String storeName;

    @NotBlank(message = "Код клиента обязателен")
    @Pattern(regexp = "[a-z0-9-]{3,40}", message = "Код клиента: строчные буквы, цифры и дефис")
    private String tenantCode;

    @NotBlank(message = "Тариф обязателен")
    @Size(max = 40, message = "Название тарифа не должно превышать 40 символов")
    private String planName;

    @NotBlank(message = "Статус обязателен")
    @Size(max = 20, message = "Статус не должен превышать 20 символов")
    private String status;

    @NotNull(message = "Количество пользователей обязательно")
    @Min(value = 1, message = "Минимум один пользователь")
    private Integer maxUsers;

    @Email(message = "Неверный email")
    @Size(max = 160, message = "Email не должен превышать 160 символов")
    private String billingEmail;

    private boolean barcodeEnabled = true;

    @NotNull(message = "Дата начала обязательна")
    private LocalDate startedOn;

    @NotNull(message = "Дата окончания обязательна")
    private LocalDate expiresOn;

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getTenantCode() {
        return tenantCode;
    }

    public void setTenantCode(String tenantCode) {
        this.tenantCode = tenantCode;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getMaxUsers() {
        return maxUsers;
    }

    public void setMaxUsers(Integer maxUsers) {
        this.maxUsers = maxUsers;
    }

    public String getBillingEmail() {
        return billingEmail;
    }

    public void setBillingEmail(String billingEmail) {
        this.billingEmail = billingEmail;
    }

    public boolean isBarcodeEnabled() {
        return barcodeEnabled;
    }

    public void setBarcodeEnabled(boolean barcodeEnabled) {
        this.barcodeEnabled = barcodeEnabled;
    }

    public LocalDate getStartedOn() {
        return startedOn;
    }

    public void setStartedOn(LocalDate startedOn) {
        this.startedOn = startedOn;
    }

    public LocalDate getExpiresOn() {
        return expiresOn;
    }

    public void setExpiresOn(LocalDate expiresOn) {
        this.expiresOn = expiresOn;
    }
}
