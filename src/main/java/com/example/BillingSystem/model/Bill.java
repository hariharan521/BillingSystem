package com.example.BillingSystem.model;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bills")
@Data
public class Bill {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String billNumber;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @JsonManagedReference
    @OneToMany(mappedBy = "bill",cascade = CascadeType.ALL)
    private List<BillItem> items;

    private Double subTotal;
    private Double loyaltyUsed;
    private Double grandTotal;

    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMode;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    private Double amountPaid;
    private Double pendingAmount;
    private  Double pointsEarned;

    private LocalDateTime createdAt;

    @PrePersist
    public void  prePersist(){
        this.createdAt=LocalDateTime.now();
    }
}
