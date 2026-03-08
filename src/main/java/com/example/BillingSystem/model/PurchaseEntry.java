package com.example.BillingSystem.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "purchase_entries")
@Data
public class PurchaseEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ProductName;

    private Integer quantity;

    private  Double purchasePrice;

    private Double totalCost;

    private String supplierName;

    private LocalDate date;

    @PrePersist
    public  void prePersist(){
        if(this.date == null){
            this.date = LocalDate.now();
        }
        if(this.totalCost == null){
            this.totalCost = this.quantity*this.purchasePrice;
        }
    }

}
