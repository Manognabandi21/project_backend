package com.yourorg.expensetracker.repository;

import com.yourorg.expensetracker.model.Budget;
import com.yourorg.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserOrderByYearDescMonthDesc(User user);
}

