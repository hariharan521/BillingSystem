package com.example.BillingSystem.Controller;

import com.example.BillingSystem.Service.PurchaseEntrySerivce;
import com.example.BillingSystem.model.PurchaseEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseEntryController {


    @Autowired
    private PurchaseEntrySerivce purchaseEntryService;

    // ── Add Purchase (Admin + Warehouse) ──
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_STAFF')")
    @PostMapping("/add")
    public PurchaseEntry addPurchase(@RequestBody PurchaseEntry entry) {
        return purchaseEntryService.addPurchaseEntry(entry);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_STAFF')")
    @GetMapping
    public List<PurchaseEntry> getAllPurchases() {
        return purchaseEntryService.getAllPurchases();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_STAFF')")
    @GetMapping("/{id}")
    public PurchaseEntry getById(@PathVariable Long id) {
        return purchaseEntryService.getPurchaseById(id);
    }

    // ── Get By Month ──
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/month/{month}/year/{year}")
    public List<PurchaseEntry> getByMonth(
            @PathVariable int month,
            @PathVariable int year) {
        return purchaseEntryService.getPurchasesByMonth(month, year);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/total/month/{month}/year/{year}")
    public Double getTotalByMonth(
            @PathVariable int month,
            @PathVariable int year) {
        return purchaseEntryService.getTotalPurchaseCostByMonth(month, year);
    }

    // ── Total Purchase Cost By Year ──
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/total/year/{year}")
    public Double getTotalByYear(@PathVariable int year) {
        return purchaseEntryService.getTotalPurchaseCostByYear(year);
    }

    // ── Delete Purchase ──
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deletePurchase(@PathVariable Long id) {
        return purchaseEntryService.deletePurchaseEntry(id);
    }


}
