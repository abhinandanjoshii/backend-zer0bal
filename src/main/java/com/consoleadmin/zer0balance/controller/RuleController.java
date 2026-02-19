package com.consoleadmin.zer0balance.controller;

import com.consoleadmin.zer0balance.dto.VendorRuleRequest;
import com.consoleadmin.zer0balance.dto.VendorRuleResponse;
import com.consoleadmin.zer0balance.service.CategorizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rules")
@RequiredArgsConstructor
public class RuleController {

    private final CategorizationService categorizationService;

    @GetMapping
    public ResponseEntity<List<VendorRuleResponse>> listRules() {
        return ResponseEntity.ok(categorizationService.listRules());
    }

    @PostMapping
    public ResponseEntity<VendorRuleResponse> upsertRule(@Valid @RequestBody VendorRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categorizationService.upsertRule(request));
    }
}
