package com.yourorg.expensetracker.service;

import com.yourorg.expensetracker.model.Expense;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {
    @Autowired
    private ExpenseRepository expenseRepository;

    public Expense save(Expense e) { return expenseRepository.save(e); }

    public List<Expense> listByUser(User user) { return expenseRepository.findByUserOrderByDateTimeDesc(user); }

    public Optional<Expense> findById(Long id) { return expenseRepository.findById(id); }

    public void delete(Long id) { expenseRepository.deleteById(id); }
}
