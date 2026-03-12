package com.expense.expense_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.expense.expense_management.model.Expense;
import com.expense.expense_management.repository.ExpenseRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public Expense addExpense(Expense expense) {

        expense.setStatus("PENDING");

        return expenseRepository.save(expense);
    }

    public List<Expense> getUserExpenses(String userId) {

        return expenseRepository.findByUserId(userId);
    }

    public List<Expense> getCompanyExpenses(String companyId){

        return expenseRepository.findByCompanyId(companyId);
    }

    public Expense approveExpense(String id){

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        expense.setStatus("APPROVED");

        return expenseRepository.save(expense);
    }

    public Expense rejectExpense(String id){

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        expense.setStatus("REJECTED");

        return expenseRepository.save(expense);
    }

    public Expense updateExpense(String id, Expense updatedExpense) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        expense.setTitle(updatedExpense.getTitle());
        expense.setDescription(updatedExpense.getDescription());
        expense.setAmount(updatedExpense.getAmount());
        expense.setCategory(updatedExpense.getCategory());
        expense.setDate(updatedExpense.getDate());

        return expenseRepository.save(expense);
    }

    public void deleteExpense(String id) {

        expenseRepository.deleteById(id);
    }

    public List<Expense> getMonthlyExpenses(String userId, int year, int month) {

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        return expenseRepository.findByUserIdAndDateBetween(userId, start, end);
    }
}