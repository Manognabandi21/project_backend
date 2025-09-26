package com.yourorg.expensetracker.dto;

import java.math.BigDecimal;

public class BudgetDto {
    private Long id;
    private String category;
    private Integer month;
    private Integer year;
    private BigDecimal amount;

    public BudgetDto() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}

