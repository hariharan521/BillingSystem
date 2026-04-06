package com.example.BillingSystem.Controller;


import com.example.BillingSystem.DTO.BillItemRequest;
import com.example.BillingSystem.DTO.BillRequest;
import com.example.BillingSystem.Service.BillingService;
import com.example.BillingSystem.model.Bill;
import com.example.BillingSystem.model.PaymentMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    @Autowired
    private BillingService billingService;

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @PostMapping("/create")
    public Bill createBill(@RequestBody BillRequest request) {
        return billingService.createBill(request);
    }

    // ── Update Bill Items ──
    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @PutMapping("/{id}/update-items")
    public Bill updateBillItems(
            @PathVariable Long id,
            @RequestBody List<BillItemRequest> newItems) {
        return billingService.updateBillItems(id, newItems);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteBill(@PathVariable Long id) {
        return billingService.deleteBill(id);
    }

    // ── Get All Bills ──
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Bill> getAllBills() {
        return billingService.getALLBills();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/{id}")
    public Bill getBill(@PathVariable Long id) {
        return billingService.getBillById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/customer/{customerId}")
    public List<Bill> getBillsByCustomer(@PathVariable Long customerId) {
        return billingService.getBillsByCustomer(customerId);
    }

    // ── Pending Bills ──
    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/pending")
    public List<Bill> getPendingBills() {
        return billingService.getPendingBills();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/credit")
    public List<Bill> getCreditBills() {
        return billingService.getCreditBills();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @PutMapping("/{id}/settle")
    public Bill settlePendingPayment(
            @PathVariable Long id,
            @RequestParam Double amount,
            @RequestParam PaymentMode mode) {
        return billingService.settlePendingPayment(id, amount, mode);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/sales/daily")
    public Double getDailySales() {
        return billingService.getDailySales();
    }


    // ── Monthly Sales ──
    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/sales/monthly")
    public Double getMonthlySales() {
        return billingService.getMonthlySales();
    }

    // ── Yearly Sales ──
    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/sales/yearly/{year}")
    public Double getYearlySales(@PathVariable int year) {
        return billingService.getYearlySales(year);
    }

    // ── Total Pending Amount ──
    @GetMapping("/pending/total")
    public Double getTotalPendingAmount() {
        return billingService.getTotalPendingAmount();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/top-selling")
    public List<Map<String, Object>> getTopSellingProducts() {
        return billingService.getTopSellingProducts();
    }

}
