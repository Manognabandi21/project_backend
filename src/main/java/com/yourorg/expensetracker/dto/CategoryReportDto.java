package com.yourorg.expensetracker.dto;

import java.math.BigDecimal;

public class CategoryReportDto {
    private String category;
    private BigDecimal total;

    public CategoryReportDto() {}

    public CategoryReportDto(String category, BigDecimal total) {
        this.category = category;
        this.total = total;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}
