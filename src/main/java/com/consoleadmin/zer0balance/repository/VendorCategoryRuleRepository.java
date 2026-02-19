package com.consoleadmin.zer0balance.repository;

import com.consoleadmin.zer0balance.model.VendorCategoryRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VendorCategoryRuleRepository extends JpaRepository<VendorCategoryRule, Long> {
    List<VendorCategoryRule> findAllByOrderByVendorKeywordAsc();
    Optional<VendorCategoryRule> findByVendorKeywordIgnoreCase(String vendorKeyword);
}
