package com.consoleadmin.zer0balance.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VendorRuleResponse {
    private Long id;
    private String vendorKeyword;
    private String categoryName;
}
