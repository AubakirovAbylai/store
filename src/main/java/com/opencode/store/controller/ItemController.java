package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import com.opencode.store.web.ItemForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/items")
public class ItemController {

    private final StoreService storeService;

    public ItemController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String items(@RequestParam(required = false) Long edit,
                        Model model) {
        ItemForm form = edit == null ? storeService.buildItemForm() : storeService.getItemForm(edit);
        fillModel(model, form, edit);
        return "items";
    }

    @PostMapping
    public String createItem(@Valid ItemForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, null);
            return "items";
        }

        try {
            storeService.createItem(form);
            redirectAttributes.addFlashAttribute("message", "Товар добавлен");
            return "redirect:/items";
        } catch (IllegalArgumentException exception) {
            fillModel(model, form, null);
            model.addAttribute("pageError", exception.getMessage());
            return "items";
        }
    }

    @PostMapping("/{id}")
    public String updateItem(@PathVariable Long id,
                            @Valid ItemForm form,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, id);
            return "items";
        }

        try {
            storeService.updateItem(id, form);
            redirectAttributes.addFlashAttribute("message", "Товар обновлен");
            return "redirect:/items";
        } catch (IllegalArgumentException exception) {
            fillModel(model, form, id);
            model.addAttribute("pageError", exception.getMessage());
            return "items";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteItem(@PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        try {
            storeService.deleteItem(id);
            redirectAttributes.addFlashAttribute("message", "Товар удален");
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("pageError", exception.getMessage());
        }

        return "redirect:/items";
    }

    private void fillModel(Model model, ItemForm form, Long editingId) {
        model.addAttribute("itemViews", storeService.getAllItemViews());
        model.addAttribute("categories", storeService.getAllCategories());
        model.addAttribute("supplierOptions", storeService.getSupplierOptions());
        model.addAttribute("itemForm", form);
        model.addAttribute("editingId", editingId);
    }
}
