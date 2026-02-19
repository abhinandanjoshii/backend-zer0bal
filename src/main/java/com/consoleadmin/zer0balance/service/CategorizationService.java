package com.consoleadmin.zer0balance.service;

import com.consoleadmin.zer0balance.dto.VendorRuleRequest;
import com.consoleadmin.zer0balance.dto.VendorRuleResponse;
import com.consoleadmin.zer0balance.model.Category;
import com.consoleadmin.zer0balance.model.VendorCategoryRule;
import com.consoleadmin.zer0balance.repository.CategoryRepository;
import com.consoleadmin.zer0balance.repository.VendorCategoryRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategorizationService {

    public static final String UNCATEGORIZED = "Uncategorized";

    private final VendorCategoryRuleRepository ruleRepository;
    private final CategoryRepository categoryRepository;

    public Category resolveCategoryForVendor(String vendorName) {
        String normalizedVendor = normalize(vendorName);

        return ruleRepository.findAllByOrderByVendorKeywordAsc().stream()
                .filter(rule -> normalizedVendor.contains(rule.getVendorKeyword()))
                .max(Comparator.comparingInt(rule -> rule.getVendorKeyword().length()))
                .map(VendorCategoryRule::getCategory)
                .orElseGet(() -> getOrCreateCategory(UNCATEGORIZED));
    }

    @Transactional
    public VendorRuleResponse upsertRule(VendorRuleRequest request) {
        Category category = getOrCreateCategory(request.getCategoryName());
        String keyword = normalize(request.getVendorKeyword());

        VendorCategoryRule rule = ruleRepository.findByVendorKeywordIgnoreCase(keyword)
                .orElseGet(VendorCategoryRule::new);

        rule.setVendorKeyword(keyword);
        rule.setCategory(category);
        VendorCategoryRule saved = ruleRepository.save(rule);

        return VendorRuleResponse.builder()
                .id(saved.getId())
                .vendorKeyword(saved.getVendorKeyword())
                .categoryName(saved.getCategory().getName())
                .build();
    }

    public List<VendorRuleResponse> listRules() {
        return ruleRepository.findAllByOrderByVendorKeywordAsc().stream()
                .map(rule -> VendorRuleResponse.builder()
                        .id(rule.getId())
                        .vendorKeyword(rule.getVendorKeyword())
                        .categoryName(rule.getCategory().getName())
                        .build())
                .toList();
    }

    @Transactional
    public Category getOrCreateCategory(String categoryName) {
        return categoryRepository.findByNameIgnoreCase(categoryName)
                .orElseGet(() -> categoryRepository.save(Category.builder()
                        .name(categoryName.trim())
                        .build()));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
