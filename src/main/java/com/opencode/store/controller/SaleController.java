package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import com.opencode.store.web.SaleForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales")
public class SaleController {

    private final StoreService storeService;

    public SaleController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String sales(Model model) {
        fillModel(model, storeService.buildSaleForm(), false);
        return "sales";
    }

    @GetMapping("/pos")
    public String cashRegister(Model model) {
        fillModel(model, storeService.buildSaleForm(), true);
        return "pos";
    }

    @PostMapping
    public String createSale(@Valid SaleForm form,
                             BindingResult bindingResult,
                             @RequestParam(defaultValue = "false") boolean pos,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form, pos);
            return pos ? "pos" : "sales";
        }

        try {
            storeService.registerSale(form);
            redirectAttributes.addFlashAttribute("message", "Продажа сохранена");
            return pos ? "redirect:/sales/pos" : "redirect:/sales";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, form, pos);
            model.addAttribute("pageError", exception.getMessage());
            return pos ? "pos" : "sales";
        }
    }

    private void fillModel(Model model, SaleForm form, boolean cashMode) {
        model.addAttribute("sales", storeService.getAllSales());
        model.addAttribute("saleDaySummaries", storeService.getSaleDaySummaries());
        model.addAttribute("itemViews", storeService.getAllItemViews());
        model.addAttribute("cashMode", cashMode);
        if (cashMode) {
            model.addAttribute("saleForm", form);
        }
    }
}
