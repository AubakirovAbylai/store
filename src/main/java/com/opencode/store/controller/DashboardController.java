package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class DashboardController {

    private final StoreService storeService;

    public DashboardController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", storeService.getDashboardStats());
        model.addAttribute("topStockItems", storeService.getTopStockItems(12));
        model.addAttribute("recentReceipts", storeService.getRecentReceipts());
        model.addAttribute("recentSales", storeService.getRecentSales());
        return "dashboard";
    }
}
