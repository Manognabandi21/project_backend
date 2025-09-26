package com.yourorg.expensetracker.repository;

import com.yourorg.expensetracker.model.Expense;
import com.yourorg.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserOrderByDateTimeDesc(User user);

    // sum by category for a given user + month+year (returns rows: [category, sum])
    @Query(value = "SELECT e.category, SUM(e.amount) FROM expenses e " +
                   "WHERE e.user_id = :userId AND MONTH(e.date_time) = :month AND YEAR(e.date_time) = :year " +
                   "GROUP BY e.category", nativeQuery = true)
    List<Object[]> findCategoryTotalsByUserAndMonth(@Param("userId") Long userId,
                                                    @Param("month") int month,
                                                    @Param("year") int year);

    // monthly totals for a given year (returns rows: [month, sum])
    @Query(value = "SELECT MONTH(e.date_time) as m, SUM(e.amount) FROM expenses e " +
                   "WHERE e.user_id = :userId AND YEAR(e.date_time) = :year " +
                   "GROUP BY m ORDER BY m", nativeQuery = true)
    List<Object[]> findMonthlyTotalsByUserAndYear(@Param("userId") Long userId,
                                                  @Param("year") int year);

    // Recurrence helper (if you added recurring fields)
    List<Expense> findByRecurringTrueAndNextRunDateLessThanEqual(LocalDate date);
}
