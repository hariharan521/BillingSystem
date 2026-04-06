package com.example.BillingSystem.Controller;

import com.example.BillingSystem.Repository.*;
import com.example.BillingSystem.model.PaymentMode;
import com.example.BillingSystem.model.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private PurchaseRepository purchaseEntryRepository;

    @GetMapping
    public Map<String, Object> getDashboard() {

        Map<String, Object> dashboard = new HashMap<>();

        // ── Date ranges ──
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd   = todayStart.plusDays(1);
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd   = monthStart.plusMonths(1);
        int currentYear          = LocalDate.now().getYear();
        int currentMonth         = LocalDate.now().getMonthValue();

        // ── Sales ──
        dashboard.put("dailySales",
                billRepository.getTotalSales(todayStart, todayEnd));
        dashboard.put("monthlySales",
                billRepository.getTotalSales(monthStart, monthEnd));
        dashboard.put("yearlySales",
                billRepository.getYearlySales(currentYear));
        dashboard.put("totalPendingAmount",
                billRepository.getTotalPendingAmount(
                        PaymentStatus.PENDING, PaymentStatus.CREDIT));

        // ── Bill counts ──
        dashboard.put("totalBillsCount",
                billRepository.count());
        dashboard.put("paidBillsCount",
                billRepository.countByPaymentStatus(PaymentStatus.PAID));
        dashboard.put("pendingBillsCount",
                billRepository.countByPaymentStatus(PaymentStatus.PENDING));
        dashboard.put("creditBillsCount",
                billRepository.countByPaymentStatus(PaymentStatus.CREDIT));

        // ── Customers ──
        dashboard.put("totalCustomers",
                customerRepository.count());

        // ── Payment mode breakdown ──
        dashboard.put("cashSales",
                billRepository.getSalesByPaymentMode(PaymentMode.CASH));
        dashboard.put("cardSales",
                billRepository.getSalesByPaymentMode(PaymentMode.CARD));
        dashboard.put("upiSales",
                billRepository.getSalesByPaymentMode(PaymentMode.UPI));

        // ── Monthly P&L ──
        Double monthlySales =
                billRepository.getTotalSales(monthStart, monthEnd);
        Double monthlyPurchase =
               purchaseEntryRepository
                        .getTotalPurchaseCostByMonth(currentMonth, currentYear);
        Double monthlyExpenses =
                expenseRepository
                        .getTotalExpensesByMonth(currentMonth, currentYear);
        Double netProfit =
                monthlySales - monthlyPurchase - monthlyExpenses;

        Map<String, Object> profitLoss = new HashMap<>();
        profitLoss.put("totalSales",    monthlySales);
        profitLoss.put("totalPurchase", monthlyPurchase);
        profitLoss.put("totalExpenses", monthlyExpenses);
        profitLoss.put("netProfit",     netProfit);
        dashboard.put("monthlyProfitLoss", profitLoss);

        // ── Low stock products (quantity < 10) ──
        dashboard.put("lowStockProducts",
                productRepository.findLowStockProducts(10));

        // ── Top selling products ──
        dashboard.put("topSellingProducts",
                billRepository.getTopSellingProductsMapped());

        // ── Sales by Payment Mode as Category ──
        Map<String, Object> salesByCategory = new HashMap<>();
        salesByCategory.put("CASH",
                billRepository.getSalesByPaymentMode(PaymentMode.CASH));
        salesByCategory.put("CARD",
                billRepository.getSalesByPaymentMode(PaymentMode.CARD));
        salesByCategory.put("UPI",
                billRepository.getSalesByPaymentMode(PaymentMode.UPI));
        dashboard.put("salesByCategory", salesByCategory);

        return dashboard;
    }
}