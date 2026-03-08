package com.example.BillingSystem.Repository;

import com.example.BillingSystem.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense , Long> {

    // Get expenses by month and year
    @Query("SELECT e FROM Expense e WHERE MONTH(e.date) = :month AND YEAR(e.date) = :year")
    List<Expense> findByMonthAndYear(@Param("month") int month,
                                     @Param("year") int year);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE MONTH(e.date) = :month AND YEAR(e.date) = :year")
    Double getTotalExpensesByMonth(@Param("month") int month,
                                   @Param("year") int year);


    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE YEAR(e.date) = :year")
    Double getTotalExpensesByYear(@Param("year") int year);

    // Get expenses by category
    List<Expense> findByCategory(com.example.BillingSystem.model.ExpenseCategory category);
}


