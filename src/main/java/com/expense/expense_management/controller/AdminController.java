package com.expense.expense_management.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.expense.expense_management.model.User;
import com.expense.expense_management.model.Expense;
import com.expense.expense_management.repository.UserRepository;
import com.expense.expense_management.repository.ExpenseRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    

    private User getLoggedInAdmin() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
    }

    // GET COMPANY USERS
    @GetMapping("/users")
    public List<User> getCompanyUsers() {

        User admin = getLoggedInAdmin();

        return userRepository.findByCompanyId(admin.getCompanyId());
    }

    // CREATE EMPLOYEE
    @PostMapping("/users")
    public ResponseEntity<User> createEmployee(@RequestBody User user) {

        User admin = getLoggedInAdmin();

        user.setCompanyId(admin.getCompanyId());
        user.setRole("USER");
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return ResponseEntity.ok(userRepository.save(user));
    }
//delete 

   @DeleteMapping("/users/{id}")
   @PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> deleteUser(@PathVariable String id) {

    User admin = getLoggedInAdmin();

    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));

    if(!admin.getCompanyId().equals(user.getCompanyId())){
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("You are not allowed to delete this user");
    }

    if(admin.getEmail().equals(user.getEmail())){
        return ResponseEntity.badRequest()
                .body("Admin cannot delete himself");
    }

    userRepository.deleteById(id);

    return ResponseEntity.ok("User deleted successfully");
}
    // COMPANY EXPENSES
    @GetMapping("/expenses")
    public List<Expense> getCompanyExpenses() {

        User admin = getLoggedInAdmin();

        return expenseRepository.findByCompanyId(admin.getCompanyId());
    }

    // APPROVE EXPENSE
    @PutMapping("/expenses/{id}/approve")
    public Expense approveExpense(@PathVariable String id){

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        expense.setStatus("APPROVED");

        return expenseRepository.save(expense);
    }

    // REJECT EXPENSE
    @PutMapping("/expenses/{id}/reject")
    public Expense rejectExpense(@PathVariable String id){

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        expense.setStatus("REJECTED");

        return expenseRepository.save(expense);
    }

    // ADMIN DASHBOARD
    @GetMapping("/stats")
    public Map<String, Object> stats() {

        User admin = getLoggedInAdmin();

        List<User> users = userRepository.findByCompanyId(admin.getCompanyId());
        List<Expense> expenses = expenseRepository.findByCompanyId(admin.getCompanyId());

        double total = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        Map<String, Object> map = new HashMap<>();

        map.put("employees", users.size());
        map.put("expenses", expenses.size());
        map.put("totalExpenseAmount", total);

        return map;
    }
}