package com.yourorg.expensetracker.service;

import com.yourorg.expensetracker.model.Account;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public Account save(Account a) { return accountRepository.save(a); }

    public List<Account> listByUser(User user) { return accountRepository.findByUserOrderByNameAsc(user); }

    public Optional<Account> findById(Long id) { return accountRepository.findById(id); }

    public void delete(Long id) { accountRepository.deleteById(id); }
}
