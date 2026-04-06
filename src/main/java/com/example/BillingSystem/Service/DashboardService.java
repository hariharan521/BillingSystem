package com.example.BillingSystem.Service;


import com.example.BillingSystem.Repository.BillRepository;
import com.example.BillingSystem.Repository.CustomerRepository;
import com.example.BillingSystem.Repository.ProductRepository;
import com.example.BillingSystem.model.Bill;
import com.example.BillingSystem.model.PaymentMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {


    @Autowired
    private BillingService billingService;

    @Autowired
    private ProfitLossService profitLossService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BillRepository billRepository;

    public Map<String,Object> getDashboardData(){
        int month = LocalDate.now().getMonthValue();
        int year = LocalDate.now().getYear();

        Map<String,Object> dashboard = new HashMap<>();

        dashboard.put("DailySales",billingService.getDailySales());
        dashboard.put("MonthlySales" , billingService.getMonthlySales());
        dashboard.put("YearlySales",billingService.getYearlySales(year));

        List<Bill> allBills = billRepository.findAll();
        dashboard.put("totalBillsCount", allBills.size());
        dashboard.put("paidBillsCount", allBills.stream()
                .filter(b -> b.getPaymentStatus().name().equals("PAID"))
                .count());

// Top selling products
        dashboard.put("topSellingProducts",
                billRepository.getTopSellingProducts());


        // ── Profit & Loss ──
        Map<String, Double> monthlyPL = profitLossService
                .getMonthlyProfitLoss(month, year);
        dashboard.put("monthlyProfitLoss", monthlyPL);


        // ── Pending Payments ──
        dashboard.put("totalPendingAmount",
                billingService.getTotalPendingAmount());
        dashboard.put("pendingBillsCount",
                billingService.getPendingBills().size());
        dashboard.put("creditBillsCount",
                billingService.getCreditBills().size());

        // ── Inventory ──
        dashboard.put("totalProducts",
                productRepository.count());
        dashboard.put("lowStockProducts",
                productRepository.findLowStockProducts(10));
// ── Customers ──
        dashboard.put("totalCustomers",
                customerRepository.count());

        // ── Payment Mode Split ──
        dashboard.put("cashSales",
                billRepository.getSalesByPaymentMode(PaymentMode.CASH));
        dashboard.put("cardSales",
                billRepository.getSalesByPaymentMode(PaymentMode.CARD));
        dashboard.put("upiSales",
                billRepository.getSalesByPaymentMode(PaymentMode.UPI));

        return dashboard;




    }
}
