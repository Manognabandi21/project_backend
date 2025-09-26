package com.yourorg.expensetracker.service;

import com.yourorg.expensetracker.model.Budget;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.repository.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BudgetService {

    @Autowired
    private BudgetRepository budgetRepository;

    public Budget save(Budget b) { return budgetRepository.save(b); }

    public List<Budget> listByUser(User user) { return budgetRepository.findByUserOrderByYearDescMonthDesc(user); }

    public Optional<Budget> findById(Long id) { return budgetRepository.findById(id); }

    public void delete(Long id) { budgetRepository.deleteById(id); }
}
