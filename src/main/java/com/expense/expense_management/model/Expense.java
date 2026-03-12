package com.expense.expense_management.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "expenses")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Expense {

    @Id
    private String id;

    private String title;
    private String description;
    private Double amount;
    private String category;
    private LocalDate date;

    private String userId;
    private String companyId;

    // NEW FIELD
    private String status;   // PENDING, APPROVED, REJECTED
}