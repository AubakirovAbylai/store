package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import com.opencode.store.web.SimpleReceiptForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/receipts")
public class ReceiptController {

    private final StoreService storeService;

    public ReceiptController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String receipts(Model model) {
        fillModel(model, storeService.buildSimpleReceiptForm());
        return "receipts-simple";
    }

    @PostMapping
    public String createReceipt(@Valid SimpleReceiptForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form);
            return "receipts-simple";
        }

        try {
            storeService.registerSimpleReceipt(form);
            redirectAttributes.addFlashAttribute("message", "Приход сохранен");
            return "redirect:/receipts";
        } catch (IllegalArgumentException exception) {
            fillModel(model, form);
            model.addAttribute("pageError", exception.getMessage());
            return "receipts-simple";
        }
    }

    private void fillModel(Model model, SimpleReceiptForm form) {
        model.addAttribute("receipts", storeService.getAllReceipts());
        model.addAttribute("receiptForm", form);
        model.addAttribute("itemViews", storeService.getAllItemViews());
    }
}
