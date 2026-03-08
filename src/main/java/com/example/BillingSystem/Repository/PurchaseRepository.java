package com.example.BillingSystem.Repository;

import com.example.BillingSystem.model.PurchaseEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<PurchaseEntry , Long> {

    @Query("SELECT p FROM PurchaseEntry p WHERE MONTH(p.date) = :month AND YEAR(p.date) = :year")
    List<PurchaseEntry> findByMonthAndYear(@Param("month") int month,
                                           @Param("year") int year);

    // Total purchase cost by month
    @Query("SELECT COALESCE(SUM(p.totalCost), 0) FROM PurchaseEntry p WHERE MONTH(p.date) = :month AND YEAR(p.date) = :year")
    Double getTotalPurchaseCostByMonth(@Param("month") int month,
                                       @Param("year") int year);

    // Total purchase cost by year
    @Query("SELECT COALESCE(SUM(p.totalCost), 0) FROM PurchaseEntry p WHERE YEAR(p.date) = :year")
    Double getTotalPurchaseCostByYear(@Param("year") int year);
}
