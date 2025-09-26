package com.yourorg.expensetracker.controller;

import com.yourorg.expensetracker.dto.ExpenseDto;
import com.yourorg.expensetracker.model.Account;
import com.yourorg.expensetracker.model.Expense;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.service.AccountService;
import com.yourorg.expensetracker.service.ExpenseService;
import com.yourorg.expensetracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ExpenseController - handles secure CRUD for expenses.
 * Supports assigning an expense to an account via ExpenseDto.accountId,
 * and recurrence template fields: recurring, recurrenceType, recurrenceInterval, nextRunDate.
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @GetMapping
    public ResponseEntity<?> list(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = userService.findByUsername(authentication.getName());
        List<Expense> list = expenseService.listByUser(user);
        List<ExpenseDto> dtos = list.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ExpenseDto dto, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = userService.findByUsername(authentication.getName());

        Expense e = new Expense();
        e.setUser(user);
        e.setCategory(dto.getCategory());
        e.setType(dto.getType());
        e.setAmount(dto.getAmount());
        e.setDateTime(dto.getDateTime());
        e.setDescription(dto.getDescription());

        // recurrence fields
        e.setRecurring(dto.getRecurring() != null ? dto.getRecurring() : false);
        e.setRecurrenceType(dto.getRecurrenceType());
        e.setRecurrenceInterval(dto.getRecurrenceInterval());
        e.setRecurrenceRule(dto.getRecurrenceRule());

        // compute initial nextRunDate if this is a recurring template
        if (e.getRecurring() != null && e.getRecurring()) {
            LocalDate start = (e.getDateTime() != null) ? e.getDateTime().toLocalDate() : LocalDate.now();
            if (dto.getNextRunDate() != null) {
                e.setNextRunDate(dto.getNextRunDate());
            } else {
                // compute the next occurrence after start using recurrenceType/interval
                String type = dto.getRecurrenceType();
                int interval = (dto.getRecurrenceInterval() == null || dto.getRecurrenceInterval() <= 0) ? 1 : dto.getRecurrenceInterval();
                LocalDate next = advanceDateForController(start, type, interval);
                e.setNextRunDate(next);
            }
        } else {
            e.setNextRunDate(null);
        }

        // account handling: attach if provided and belongs to user
        if (dto.getAccountId() != null) {
            Optional<Account> maybeAccount = accountService.findById(dto.getAccountId());
            if (maybeAccount.isEmpty()) {
                return ResponseEntity.badRequest().body("Account not found");
            }
            Account acc = maybeAccount.get();
            if (!acc.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body("Account does not belong to the authenticated user");
            }
            e.setAccount(acc);
        }

        Expense saved = expenseService.save(e);
        return ResponseEntity.created(URI.create("/api/expenses/" + saved.getId())).body(toDto(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = userService.findByUsername(authentication.getName());

        Optional<Expense> maybe = expenseService.findById(id);
        if (maybe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Expense exp = maybe.get();
        if (!exp.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(toDto(exp));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody ExpenseDto dto, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = userService.findByUsername(authentication.getName());

        Optional<Expense> maybe = expenseService.findById(id);
        if (maybe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Expense exp = maybe.get();
        if (!exp.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        exp.setCategory(dto.getCategory());
        exp.setType(dto.getType());
        exp.setAmount(dto.getAmount());
        exp.setDateTime(dto.getDateTime());
        exp.setDescription(dto.getDescription());

        // recurrence fields update
        boolean isRecurring = dto.getRecurring() != null ? dto.getRecurring() : false;
        exp.setRecurring(isRecurring);
        exp.setRecurrenceType(dto.getRecurrenceType());
        exp.setRecurrenceInterval(dto.getRecurrenceInterval());
        exp.setRecurrenceRule(dto.getRecurrenceRule());

        if (isRecurring) {
            // if client provided explicit nextRunDate, use it; otherwise compute next after dateTime
            if (dto.getNextRunDate() != null) {
                exp.setNextRunDate(dto.getNextRunDate());
            } else {
                LocalDate start = (exp.getDateTime() != null) ? exp.getDateTime().toLocalDate() : LocalDate.now();
                String type = dto.getRecurrenceType();
                int interval = (dto.getRecurrenceInterval() == null || dto.getRecurrenceInterval() <= 0) ? 1 : dto.getRecurrenceInterval();
                LocalDate next = advanceDateForController(start, type, interval);
                exp.setNextRunDate(next);
            }
        } else {
            // if recurrence cleared, remove nextRunDate
            exp.setNextRunDate(null);
        }

        // handle account change: clear or set
        if (dto.getAccountId() == null) {
            exp.setAccount(null);
        } else {
            Optional<Account> maybeAccount = accountService.findById(dto.getAccountId());
            if (maybeAccount.isEmpty()) {
                return ResponseEntity.badRequest().body("Account not found");
            }
            Account acc = maybeAccount.get();
            if (!acc.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body("Account does not belong to the authenticated user");
            }
            exp.setAccount(acc);
        }

        Expense saved = expenseService.save(exp);
        return ResponseEntity.ok(toDto(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = userService.findByUsername(authentication.getName());

        Optional<Expense> maybe = expenseService.findById(id);
        if (maybe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Expense exp = maybe.get();
        if (!exp.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        expenseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ExpenseDto toDto(Expense e) {
        ExpenseDto dto = new ExpenseDto();
        dto.setId(e.getId());
        dto.setCategory(e.getCategory());
        dto.setType(e.getType());
        dto.setAmount(e.getAmount());
        dto.setDateTime(e.getDateTime());
        dto.setDescription(e.getDescription());
        dto.setRecurring(e.getRecurring());
        dto.setRecurrenceRule(e.getRecurrenceRule());
        dto.setRecurrenceType(e.getRecurrenceType());
        dto.setRecurrenceInterval(e.getRecurrenceInterval());
        dto.setNextRunDate(e.getNextRunDate());
        if (e.getAccount() != null) {
            dto.setAccountId(e.getAccount().getId());
        }
        return dto;
    }

    /**
     * Helper used when creating/updating templates to compute the next run date after a given date.
     */
    private LocalDate advanceDateForController(LocalDate date, String type, int interval) {
        if (type == null) {
            // default behavior: next day
            return date.plusDays(interval > 0 ? interval : 1);
        }
        if ("WEEKLY".equalsIgnoreCase(type)) return date.plusWeeks(interval);
        if ("MONTHLY".equalsIgnoreCase(type)) return date.plusMonths(interval);
        // DAILY or unknown -> treat as DAILY
        return date.plusDays(interval);
    }
}
