package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import com.opencode.store.web.CategoryForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final StoreService storeService;

    public CategoryController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String categories(Model model) {
        fillModel(model, storeService.buildCategoryForm(), null);
        return "categories";
    }

    @PostMapping
    public String createCategory(@Valid CategoryForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, null);
            return "categories";
        }

        try {
            storeService.createCategory(form);
            redirectAttributes.addFlashAttribute("message", "Категория создана");
            return "redirect:/categories";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, form, null);
            model.addAttribute("pageError", exception.getMessage());
            return "categories";
        }
    }

    @GetMapping("/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {
        fillModel(model, storeService.getCategoryForm(id), id);
        return "categories";
    }

    @PostMapping("/{id}")
    public String updateCategory(@PathVariable Long id,
                                @Valid CategoryForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, id);
            return "categories";
        }

        try {
            storeService.updateCategory(id, form);
            redirectAttributes.addFlashAttribute("message", "Категория обновлена");
            return "redirect:/categories";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, form, id);
            model.addAttribute("pageError", exception.getMessage());
            return "categories";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            storeService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("message", "Категория удалена");
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("pageError", exception.getMessage());
        }
        return "redirect:/categories";
    }

    private void fillModel(Model model, CategoryForm form, Long editingCategoryId) {
        model.addAttribute("categories", storeService.getAllCategories());
        model.addAttribute("categoryItemCounts", storeService.getCategoryItemCounts());
        model.addAttribute("categoryForm", form);
        model.addAttribute("editingCategoryId", editingCategoryId);
    }
}
