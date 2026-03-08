package com.example.BillingSystem.model;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Data
public class Expense {

    @Id
    @GeneratedValue
    private Long id;

    @Enumerated(EnumType.STRING)
    private ExpenseCategory category;

    private  String description;

    private Double amount;
    private LocalDate date;

    @PrePersist
    public void prePersist(){
        if (this.date == null){
            this.date= LocalDate.now();
        }
    }
}
