package com.myAirtel.MyAirtel.inventory.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.myAirtel.MyAirtel.inventory.service.InventoryService;

@Controller
public class DashboardController {

    private final InventoryService inventoryService;

    public DashboardController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalAssets", inventoryService.totalAssets());
        model.addAttribute("statusCounts", inventoryService.countByStatus());
        model.addAttribute("latestMovements", inventoryService.latestMovements());
        return "dashboard";
    }
}
