package com.expense.expense_management.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.expense.expense_management.model.Expense;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends MongoRepository<Expense, String> {

    List<Expense> findByUserId(String userId);

    List<Expense> findByCompanyId(String companyId);

    List<Expense> findByUserIdAndDateBetween(
            String userId,
            LocalDate start,
            LocalDate end
    );

    List<Expense> findByCompanyIdAndStatus(String companyId, String status);
}