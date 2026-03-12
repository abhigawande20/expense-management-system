package com.expense.expense_management.repository;

import com.expense.expense_management.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    List<User> findByCompanyId(String companyId);

    List<User> findByRole(String role);
}