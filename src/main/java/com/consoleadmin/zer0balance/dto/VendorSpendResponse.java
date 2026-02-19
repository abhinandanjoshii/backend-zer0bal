package com.consoleadmin.zer0balance.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class VendorSpendResponse {
    private String vendorName;
    private BigDecimal totalSpend;
}
