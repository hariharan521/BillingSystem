package com.example.BillingSystem.Controller;

import com.example.BillingSystem.Service.ProfitLossService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/profitloss")
public class ProfitLossController {
    @Autowired
    private ProfitLossService profitLossService;

    // ── Monthly Profit & Loss ──
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/monthly/{month}/{year}")
    public Map<String, Double> getMonthlyProfitLoss(
            @PathVariable int month,
            @PathVariable int year) {
        return profitLossService.getMonthlyProfitLoss(month, year);
    }

    // ── Yearly Profit & Loss ──
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/yearly/{year}")
    public Map<String, Double> getYearlyProfitLoss(
            @PathVariable int year) {
        return profitLossService.getYearlyProfitLoss(year);
    }

}
