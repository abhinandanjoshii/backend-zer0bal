package com.consoleadmin.zer0balance.service;

import com.consoleadmin.zer0balance.dto.DashboardResponse;
import com.consoleadmin.zer0balance.dto.ExpenseResponse;
import com.consoleadmin.zer0balance.dto.VendorSpendResponse;
import com.consoleadmin.zer0balance.model.Expense;
import com.consoleadmin.zer0balance.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseService expenseService;

    public DashboardResponse getDashboard(YearMonth month) {
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        Map<String, BigDecimal> totalsPerCategory = new LinkedHashMap<>();
        for (Object[] row : expenseRepository.findMonthlyCategoryTotals(startDate, endDate)) {
            totalsPerCategory.put((String) row[0], (BigDecimal) row[1]);
        }

        List<VendorSpendResponse> topVendors = expenseRepository
                .findTopVendorsBySpend(startDate, endDate, PageRequest.of(0, 5))
                .stream()
                .map(row -> VendorSpendResponse.builder()
                        .vendorName((String) row[0])
                        .totalSpend((BigDecimal) row[1])
                        .build())
                .toList();

        List<Expense> anomalies = expenseRepository.findByExpenseDateBetweenAndAnomalyTrue(startDate, endDate);
        List<ExpenseResponse> anomalyResponses = anomalies.stream().map(expenseService::toResponse).toList();

        return DashboardResponse.builder()
                .month(month.toString())
                .totalsPerCategory(totalsPerCategory)
                .topVendors(topVendors)
                .anomalyCount(anomalyResponses.size())
                .anomalies(anomalyResponses)
                .build();
    }
}
