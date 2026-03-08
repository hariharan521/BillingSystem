package com.example.BillingSystem.Service;


import com.example.BillingSystem.Repository.ProductRepository;
import com.example.BillingSystem.Repository.PurchaseRepository;
import com.example.BillingSystem.model.Product;
import com.example.BillingSystem.model.PurchaseEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PurchaseEntrySerivce {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private ProductRepository productRepository;

    public PurchaseEntry addPurchaseEntry(PurchaseEntry entry){
        entry.setTotalCost(entry.getQuantity()*entry.getPurchasePrice());

        if(entry.getDate() == null){
            entry.setDate(LocalDate.now());

        }
        Product product = productRepository.findByName(entry.getProductName());
        if (product != null) {
            product.setQuantity(product.getQuantity() + entry.getQuantity());
            productRepository.save(product);
        }

        return purchaseRepository.save(entry);
    }
    public List<PurchaseEntry> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    // ── Get Purchase By ID ──
    public PurchaseEntry getPurchaseById(Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase entry not found"));
    }

    // ── Get Purchases By Month ──
    public List<PurchaseEntry> getPurchasesByMonth(int month, int year) {
        return purchaseRepository.findByMonthAndYear(month, year);
    }
    public Double getTotalPurchaseCostByMonth(int month, int year) {
        return purchaseRepository.getTotalPurchaseCostByMonth(month, year);
    }

    // ── Get Total Purchase Cost By Year ──
    public Double getTotalPurchaseCostByYear(int year) {
        return purchaseRepository.getTotalPurchaseCostByYear(year);
    }

    // ── Delete Purchase Entry ──
    public String deletePurchaseEntry(Long id) {
        PurchaseEntry entry = getPurchaseById(id);
        purchaseRepository.delete(entry);
        return "Purchase entry deleted successfully";
    }
}
