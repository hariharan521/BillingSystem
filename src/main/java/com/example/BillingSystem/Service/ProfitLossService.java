package com.example.BillingSystem.Service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProfitLossService {

    @Autowired
    private BillingService billingService;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private PurchaseEntrySerivce purchaseEntrySerivce;


    public Map<String , Double> getMonthlyProfitLoss(int month,int year){

        Double totalSales = purchaseEntrySerivce.getTotalPurchaseCostByMonth(month,year);
        LocalDateTime start = LocalDate.of(year,month,1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        Double sales = billingService.getMonthlySales();
        // Total Purchase Cost
        Double totalPurchase = purchaseEntrySerivce
                .getTotalPurchaseCostByMonth(month, year);

        // Total Expenses
        Double totalExpenses = expenseService
                .getTotalExpensesByMonth(month, year);

        // Profit = Sales - Purchase - Expenses
        Double profit = sales - totalPurchase - totalExpenses;

        Map<String, Double> result = new HashMap<>();
        result.put("totalSales", sales);
        result.put("totalPurchase", totalPurchase);
        result.put("totalExpenses", totalExpenses);
        result.put("netProfit", profit);
        result.put("isProfit", profit >= 0 ? 1.0 : 0.0);

        return result;
    }
    public Map<String, Double> getYearlyProfitLoss(int year) {

        // Total Sales
        Double sales = billingService.getYearlySales(year);

        // Total Purchase Cost
        Double totalPurchase = purchaseEntrySerivce
                .getTotalPurchaseCostByYear(year);

        // Total Expenses
        Double totalExpenses = expenseService
                .getTotalExpensesByYear(year);

        // Profit = Sales - Purchase - Expenses
        Double profit = sales - totalPurchase - totalExpenses;

        Map<String, Double> result = new HashMap<>();
        result.put("totalSales", sales);
        result.put("totalPurchase", totalPurchase);
        result.put("totalExpenses", totalExpenses);
        result.put("netProfit", profit);
        result.put("isProfit", profit >= 0 ? 1.0 : 0.0);

        return result;
    }
}
