package com.example.BillingSystem.Controller;


import com.example.BillingSystem.Service.ExpenseService;
import com.example.BillingSystem.model.Expense;
import com.example.BillingSystem.model.ExpenseCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public Expense addExpense(@RequestBody Expense expense){
        return expenseService.addExpense(expense);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Expense>getAllExpense(){
        return  expenseService.getAllExpense();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public  Expense getExpenseById(@PathVariable Long id){
        return expenseService.getExpenseByID(id);

    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/month/{month}/year/{year}")
    public List<Expense> getByMonth(
            @PathVariable int month,
            @PathVariable int year) {
        return expenseService.getExpensesByMonth(month, year);
    }


    // ── Get Total By Month ──
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/total/month/{month}/year/{year}")
    public Double getTotalByMonth(
            @PathVariable int month,
            @PathVariable int year) {
        return expenseService.getTotalExpensesByMonth(month, year);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/total/year/{year}")
    public Double getTotalByYear(@PathVariable int year) {
        return expenseService.getTotalExpensesByYear(year);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/category/{category}")
    public List<Expense> getByCategory(
            @PathVariable ExpenseCategory category) {
        return expenseService.getExpensesByCategory(category);
    }
    // ── Update Expense ──
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Expense updateExpense(
            @PathVariable Long id,
            @RequestBody Expense expense) {
        return expenseService.updateExpense(id, expense);
    }

    // ── Delete Expense ──
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteExpense(@PathVariable Long id) {
        return expenseService.deleteExpense(id);
    }

}
