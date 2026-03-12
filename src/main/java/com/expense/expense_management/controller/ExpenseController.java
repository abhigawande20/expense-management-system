package com.expense.expense_management.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.expense.expense_management.model.Expense;
import com.expense.expense_management.model.User;
import com.expense.expense_management.repository.UserRepository;
import com.expense.expense_management.repository.ExpenseRepository;
import com.expense.expense_management.service.ExpenseService;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@CrossOrigin
public class ExpenseController {

    private final ExpenseService expenseService;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    private User getLoggedInUser() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ================= ADD EXPENSE =================

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Expense submitExpense(@RequestBody Expense expense) {

        User loggedUser = getLoggedInUser();

        if(loggedUser.getRole().equals("USER")){
            expense.setUserId(loggedUser.getEmail());
        }

        expense.setCompanyId(loggedUser.getCompanyId());
        expense.setStatus("PENDING");

        return expenseService.addExpense(expense);
    }

    // ================= USER EXPENSE =================

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public List<Expense> myExpenses(){

        User user = getLoggedInUser();

        return expenseRepository.findByUserId(user.getEmail());
    }

    // ================= ADMIN COMPANY EXPENSE =================

    @GetMapping("/company")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Expense> companyExpenses(){

        User admin = getLoggedInUser();

        return expenseRepository.findByCompanyId(admin.getCompanyId());
    }

    // ================= UPDATE EXPENSE =================

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Expense updateExpense(@PathVariable String id,
                                 @RequestBody Expense updatedExpense){

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        expense.setTitle(updatedExpense.getTitle());
        expense.setAmount(updatedExpense.getAmount());

        return expenseRepository.save(expense);
    }

    // ================= DELETE EXPENSE =================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteExpense(@PathVariable String id){

        User admin = getLoggedInUser();

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        if(!admin.getCompanyId().equals(expense.getCompanyId())){
            throw new RuntimeException("Unauthorized");
        }

        expenseRepository.deleteById(id);
    }
}