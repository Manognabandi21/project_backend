package com.yourorg.expensetracker.controller;

import com.yourorg.expensetracker.dto.BudgetDto;
import com.yourorg.expensetracker.model.Budget;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.service.BudgetService;
import com.yourorg.expensetracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<?> list(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        List<Budget> budgets = budgetService.listByUser(user);
        List<BudgetDto> dtos = budgets.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody BudgetDto dto, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        Budget b = new Budget();
        b.setUser(user);
        b.setCategory(dto.getCategory());
        b.setMonth(dto.getMonth());
        b.setYear(dto.getYear());
        b.setAmount(dto.getAmount());
        Budget saved = budgetService.save(b);
        return ResponseEntity.created(URI.create("/api/budgets/" + saved.getId())).body(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody BudgetDto dto, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return budgetService.findById(id).map(b -> {
            if (!b.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).build();
            b.setCategory(dto.getCategory());
            b.setMonth(dto.getMonth());
            b.setYear(dto.getYear());
            b.setAmount(dto.getAmount());
            Budget saved = budgetService.save(b);
            return ResponseEntity.ok(toDto(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return budgetService.findById(id).map(b -> {
            if (!b.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).build();
            budgetService.delete(id);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    private BudgetDto toDto(Budget b) {
        BudgetDto d = new BudgetDto();
        d.setId(b.getId());
        d.setCategory(b.getCategory());
        d.setMonth(b.getMonth());
        d.setYear(b.getYear());
        d.setAmount(b.getAmount());
        return d;
    }
}

