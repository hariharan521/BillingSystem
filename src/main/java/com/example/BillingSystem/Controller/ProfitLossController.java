package com.example.BillingSystem.Controller;

import com.example.BillingSystem.Repository.*;
import com.example.BillingSystem.model.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/profitloss")
@PreAuthorize("hasRole('ADMIN')")
public class ProfitLossController {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private PurchaseRepository purchaseEntryRepository;

    // ── Monthly P&L for entire year ──
    @GetMapping("/monthly")
    public List<Map<String, Object>> getMonthlyProfitLoss(
            @RequestParam int year) {

        List<Map<String, Object>> result = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            LocalDateTime start = LocalDate.of(year, month, 1)
                    .atStartOfDay();
            LocalDateTime end = start.plusMonths(1);

            Double sales = billRepository
                    .getTotalSales(start, end);
            Double purchase = purchaseEntryRepository
                    .getTotalPurchaseCostByMonth(month, year);
            Double expenses = expenseRepository
                    .getTotalExpensesByMonth(month, year);
            Double netProfit = sales - purchase - expenses;

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", getMonthName(month));
            monthData.put("monthNumber", month);
            monthData.put("totalSales", sales);
            monthData.put("totalPurchase", purchase);
            monthData.put("totalExpenses", expenses);
            monthData.put("netProfit", netProfit);
            result.add(monthData);
        }
        return result;
    }

    // ── Yearly P&L ──
    @GetMapping("/yearly")
    public Map<String, Object> getYearlyProfitLoss() {
        int year = LocalDate.now().getYear();

        Double sales = billRepository.getYearlySales(year);
        Double purchase = purchaseEntryRepository
                .getTotalPurchaseCostByYear(year);
        Double expenses = expenseRepository
                .getTotalExpensesByYear(year);
        Double netProfit = sales - purchase - expenses;

        Map<String, Object> result = new HashMap<>();
        result.put("year", year);
        result.put("totalSales", sales);
        result.put("totalPurchase", purchase);
        result.put("totalExpenses", expenses);
        result.put("netProfit", netProfit);
        return result;
    }

    // ── Month name helper ──
    private String getMonthName(int month) {
        String[] months = {
                "Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"
        };
        return months[month - 1];
    }
}
