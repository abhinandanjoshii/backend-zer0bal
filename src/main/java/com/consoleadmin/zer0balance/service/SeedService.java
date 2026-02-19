package com.consoleadmin.zer0balance.service;

import com.consoleadmin.zer0balance.dto.VendorRuleRequest;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeedService {

    private final CategorizationService categorizationService;

    @PostConstruct
    public void seedDefaults() {
        List<VendorRuleRequest> defaults = List.of(
                create("swiggy", "Food"),
                create("zomato", "Food"),
                create("uber", "Transport"),
                create("ola", "Transport"),
                create("amazon", "Shopping"),
                create("flipkart", "Shopping")
        );

        defaults.forEach(categorizationService::upsertRule);
        categorizationService.getOrCreateCategory(CategorizationService.UNCATEGORIZED);
    }

    private VendorRuleRequest create(String vendorKeyword, String categoryName) {
        VendorRuleRequest request = new VendorRuleRequest();
        request.setVendorKeyword(vendorKeyword);
        request.setCategoryName(categoryName);
        return request;
    }
}
