package com.yourorg.expensetracker.service;

import com.yourorg.expensetracker.dto.CategoryReportDto;
import com.yourorg.expensetracker.dto.MonthlyReportDto;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private ExpenseRepository expenseRepository;

    /**
     * Returns list of CategoryReportDto for the given userId, month and year.
     */
    public List<CategoryReportDto> categoryReport(Long userId, int month, int year) {
        List<Object[]> rows = expenseRepository.findCategoryTotalsByUserAndMonth(userId, month, year);
        List<CategoryReportDto> out = new ArrayList<>();
        for (Object[] r : rows) {
            String cat = r[0] != null ? r[0].toString() : "Uncategorized";
            BigDecimal total = toBigDecimal(r[1]);
            out.add(new CategoryReportDto(cat, total));
        }
        return out;
    }

    /**
     * Returns monthly totals across a year for the given userId.
     * month values are 1..12
     */
    public List<MonthlyReportDto> monthlyTotals(Long userId, int year) {
        List<Object[]> rows = expenseRepository.findMonthlyTotalsByUserAndYear(userId, year);
        List<MonthlyReportDto> out = new ArrayList<>();
        for (Object[] r : rows) {
            Integer month = r[0] != null ? ((Number) r[0]).intValue() : 0;
            BigDecimal total = toBigDecimal(r[1]);
            out.add(new MonthlyReportDto(month, total));
        }
        return out;
    }

    private BigDecimal toBigDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        if (o instanceof BigDecimal) return (BigDecimal) o;
        if (o instanceof Number) return BigDecimal.valueOf(((Number) o).doubleValue());
        try { return new BigDecimal(o.toString()); } catch (Exception ex) { return BigDecimal.ZERO; }
    }
}
