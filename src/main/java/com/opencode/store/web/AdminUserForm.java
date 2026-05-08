package com.opencode.store.web;

import com.opencode.store.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AdminUserForm {

    @NotBlank(message = "Имя сотрудника обязательно")
    @Size(max = 120, message = "Имя не должно превышать 120 символов")
    private String fullName;

    @NotBlank(message = "Логин обязателен")
    @Size(max = 80, message = "Логин не должен превышать 80 символов")
    private String username;

    private String password;

    @NotNull(message = "Роль обязательна")
    private UserRole role = UserRole.CASHIER;

    private boolean enabled = true;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
