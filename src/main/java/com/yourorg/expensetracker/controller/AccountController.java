package com.yourorg.expensetracker.controller;

import com.yourorg.expensetracker.dto.AccountDto;
import com.yourorg.expensetracker.model.Account;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.service.AccountService;
import com.yourorg.expensetracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<?> list(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        List<Account> accounts = accountService.listByUser(user);
        List<AccountDto> dtos = accounts.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody AccountDto dto, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        Account a = new Account();
        a.setName(dto.getName());
        a.setType(dto.getType());
        a.setBalance(dto.getBalance() != null ? dto.getBalance() : null);
        a.setUser(user);
        Account saved = accountService.save(a);
        return ResponseEntity.created(URI.create("/api/accounts/" + saved.getId())).body(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody AccountDto dto, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return accountService.findById(id).map(acc -> {
            if (!acc.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).build();
            acc.setName(dto.getName());
            acc.setType(dto.getType());
            acc.setBalance(dto.getBalance());
            Account saved = accountService.save(acc);
            return ResponseEntity.ok(toDto(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return accountService.findById(id).map(acc -> {
            if (!acc.getUser().getId().equals(user.getId())) return ResponseEntity.status(403).build();
            accountService.delete(id);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    private AccountDto toDto(Account a) {
        AccountDto d = new AccountDto();
        d.setId(a.getId());
        d.setName(a.getName());
        d.setType(a.getType());
        d.setBalance(a.getBalance());
        return d;
    }
}

