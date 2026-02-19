package com.consoleadmin.zer0balance.controller;

import com.consoleadmin.zer0balance.dto.CreateExpenseRequest;
import com.consoleadmin.zer0balance.dto.CsvUploadResponse;
import com.consoleadmin.zer0balance.dto.ExpenseResponse;
import com.consoleadmin.zer0balance.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> addExpense(@Valid @RequestBody CreateExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseService.createManualExpense(request));
    }

    @PostMapping(value = "/upload-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvUploadResponse> uploadCsv(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(expenseService.importFromCsv(file));
    }
}
