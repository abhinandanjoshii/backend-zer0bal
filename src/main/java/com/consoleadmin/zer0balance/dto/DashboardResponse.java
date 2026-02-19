package com.consoleadmin.zer0balance.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardResponse {
    private String month;
    private Map<String, BigDecimal> totalsPerCategory;
    private List<VendorSpendResponse> topVendors;
    private long anomalyCount;
    private List<ExpenseResponse> anomalies;
}
