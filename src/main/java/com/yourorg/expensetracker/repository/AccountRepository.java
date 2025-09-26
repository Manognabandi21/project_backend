package com.yourorg.expensetracker.repository;

import com.yourorg.expensetracker.model.Account;
import com.yourorg.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByUserOrderByNameAsc(User user);
}

