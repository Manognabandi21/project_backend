package com.yourorg.expensetracker.dto;

import java.math.BigDecimal;

public class MonthlyReportDto {
    private Integer month;
    private BigDecimal total;

    public MonthlyReportDto() {}

    public MonthlyReportDto(Integer month, BigDecimal total) {
        this.month = month;
        this.total = total;
    }

    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}
