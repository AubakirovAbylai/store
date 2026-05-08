package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StoreService storeService;

    public StockController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String stock(Model model) {
        model.addAttribute("itemViews", storeService.getAllItemViews());
        return "stock";
    }
}
