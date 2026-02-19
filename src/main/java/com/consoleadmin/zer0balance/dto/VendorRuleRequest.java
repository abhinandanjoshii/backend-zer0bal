package com.consoleadmin.zer0balance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VendorRuleRequest {

    @NotBlank
    private String vendorKeyword;

    @NotBlank
    private String categoryName;
}
