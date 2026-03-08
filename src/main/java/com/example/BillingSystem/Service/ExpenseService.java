package com.example.BillingSystem.Service;


import com.example.BillingSystem.Repository.ExpenseRepository;
import com.example.BillingSystem.model.Expense;
import com.example.BillingSystem.model.ExpenseCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {
    @Autowired
    private ExpenseRepository expenseRepository;

    public Expense addExpense(Expense expense){
        if(expense.getDate()==null){
            expense.setDate(LocalDate.now());

        }
        return expenseRepository.save(expense);
    }

    public List<Expense>getAllExpense(){
        return expenseRepository.findAll();
    }

    public Expense getExpenseByID(Long id){
        return  expenseRepository.findById(id).orElseThrow(()-> new RuntimeException("Expense Not Found"));
    }

    public List<Expense> getExpensesByMonth(int month, int year) {
        return expenseRepository.findByMonthAndYear(month, year);
    }

    public Double getTotalExpensesByMonth(int month, int year) {
        return expenseRepository.getTotalExpensesByMonth(month, year);
    }

    public Double getTotalExpensesByYear(int year) {
        return expenseRepository.getTotalExpensesByYear(year);
    }

    public List<Expense> getExpensesByCategory(ExpenseCategory category) {
        return expenseRepository.findByCategory(category);
    }

    public Expense updateExpense(Long id, Expense details){
         Expense expense = getExpenseByID(id);
         expense.setCategory(details.getCategory());
         expense.setDescription(details.getDescription());
         expense.setAmount(details.getAmount());
         expense.setDate(details.getDate());
         return expenseRepository.save(expense);
    }

    public String deleteExpense(Long id){
        Expense expense = getExpenseByID(id);
        expenseRepository.delete(expense);
        return "Expense Deleted Successfully";
    }

}
