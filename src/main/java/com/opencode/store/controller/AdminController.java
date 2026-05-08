package com.opencode.store.controller;

import com.opencode.store.entity.UserRole;
import com.opencode.store.service.StoreService;
import com.opencode.store.web.AdminUserForm;
import com.opencode.store.web.SubscriptionForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final StoreService storeService;

    public AdminController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String admin(@RequestParam(required = false) Long editUser,
                        Model model) {
        AdminUserForm userForm = editUser == null ? storeService.buildAdminUserForm() : storeService.getAdminUserForm(editUser);
        fillModel(model, userForm, editUser, storeService.buildSubscriptionForm());
        return "admin";
    }

    @PostMapping("/users")
    public String createUser(@Valid AdminUserForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, null, storeService.buildSubscriptionForm());
            return "admin";
        }

        try {
            storeService.createAdminUser(form);
            redirectAttributes.addFlashAttribute("message", "Сотрудник создан");
            return "redirect:/admin";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, form, null, storeService.buildSubscriptionForm());
            model.addAttribute("userPageError", exception.getMessage());
            return "admin";
        }
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable Long id,
                             @Valid AdminUserForm form,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, id, storeService.buildSubscriptionForm());
            return "admin";
        }

        try {
            storeService.updateAdminUser(id, form, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Сотрудник обновлен");
            return "redirect:/admin";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, form, id, storeService.buildSubscriptionForm());
            model.addAttribute("userPageError", exception.getMessage());
            return "admin";
        }
    }

    @PostMapping("/subscription")
    public String updateSubscription(@Valid SubscriptionForm form,
                                     BindingResult bindingResult,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, storeService.buildAdminUserForm(), null, form);
            return "admin";
        }

        try {
            storeService.updateSubscription(form);
            redirectAttributes.addFlashAttribute("message", "Подписка обновлена");
            return "redirect:/admin";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, storeService.buildAdminUserForm(), null, form);
            model.addAttribute("subscriptionPageError", exception.getMessage());
            return "admin";
        }
    }

    private void fillModel(Model model,
                           AdminUserForm userForm,
                           Long editingUserId,
                           SubscriptionForm subscriptionForm) {
        model.addAttribute("users", storeService.getAllAdminUsers());
        model.addAttribute("clientCount", storeService.getClientCount());
        model.addAttribute("totalUsersCount", storeService.getTotalUsersCount());
        model.addAttribute("activeUsersCount", storeService.getActiveUsersCount());
        model.addAttribute("availableSeatsCount", storeService.getAvailableSeatsCount());
        model.addAttribute("userForm", userForm);
        model.addAttribute("editingUserId", editingUserId);
        model.addAttribute("subscriptionForm", subscriptionForm);
        model.addAttribute("roleOptions", List.of(UserRole.values()));
        model.addAttribute("subscriptionStatusOptions", List.of("TRIAL", "ACTIVE", "PAST_DUE", "PAUSED"));
    }
}
