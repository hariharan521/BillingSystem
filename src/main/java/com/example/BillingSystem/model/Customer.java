package com.example.BillingSystem.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "customers")
@Data
public class Customer {
    @Id
    @GeneratedValue
    private Long id;

    private String fullName;

    @Column(unique = true)
    private String phone;

    private String address;

    @Column(nullable = false)
    private Double loyaltyPoints = 0.0;

    @Column(nullable = false)
    private Double totalSpent = 0.0;

    @Column(nullable = false)
    private Integer totalBills = 0;
}