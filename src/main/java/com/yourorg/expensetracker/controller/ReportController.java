package com.yourorg.expensetracker.controller;

import com.yourorg.expensetracker.dto.CategoryReportDto;
import com.yourorg.expensetracker.dto.MonthlyReportDto;
import com.yourorg.expensetracker.model.User;
import com.yourorg.expensetracker.service.ReportService;
import com.yourorg.expensetracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;

    /**
     * GET /api/reports/category?month=9&year=2025
     * returns category totals for the given month/year for the authenticated user.
     */
    @GetMapping("/category")
    public ResponseEntity<?> categoryReport(@RequestParam(required = false) Integer month,
                                            @RequestParam(required = false) Integer year,
                                            Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        // default to current month/year if not provided
        LocalDate now = LocalDate.now();
        int m = month != null ? month : now.getMonthValue();
        int y = year != null ? year : now.getYear();

        User user = userService.findByUsername(authentication.getName());
        List<CategoryReportDto> data = reportService.categoryReport(user.getId(), m, y);
        return ResponseEntity.ok(data);
    }

    /**
     * GET /api/reports/monthly?year=2025
     * returns monthly totals (month -> total) for the given year for the authenticated user.
     */
    @GetMapping("/monthly")
    public ResponseEntity<?> monthlyReport(@RequestParam(required = false) Integer year,
                                           Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        LocalDate now = LocalDate.now();
        int y = year != null ? year : now.getYear();

        User user = userService.findByUsername(authentication.getName());
        List<MonthlyReportDto> data = reportService.monthlyTotals(user.getId(), y);
        return ResponseEntity.ok(data);
    }
}
