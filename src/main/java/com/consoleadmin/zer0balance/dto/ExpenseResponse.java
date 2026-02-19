package com.consoleadmin.zer0balance.dto;

import com.consoleadmin.zer0balance.model.ExpenseSource;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class ExpenseResponse {
    private Long id;
    private LocalDate date;
    private BigDecimal amount;
    private String vendorName;
    private String description;
    private String category;
    private boolean anomaly;
    private ExpenseSource source;
}
