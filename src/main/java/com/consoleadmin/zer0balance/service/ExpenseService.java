package com.consoleadmin.zer0balance.service;

import com.consoleadmin.zer0balance.dto.CreateExpenseRequest;
import com.consoleadmin.zer0balance.dto.CsvUploadResponse;
import com.consoleadmin.zer0balance.dto.ExpenseResponse;
import com.consoleadmin.zer0balance.model.Category;
import com.consoleadmin.zer0balance.model.Expense;
import com.consoleadmin.zer0balance.model.ExpenseSource;
import com.consoleadmin.zer0balance.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategorizationService categorizationService;

    public ExpenseResponse createManualExpense(CreateExpenseRequest request) {
        Expense saved = saveExpense(
                request.getDate(),
                request.getAmount(),
                request.getVendorName(),
                request.getDescription(),
                ExpenseSource.MANUAL
        );
        return toResponse(saved);
    }

    public CsvUploadResponse importFromCsv(MultipartFile file) {
        int savedCount = 0;
        int anomalyCount = 0;
        int skippedCount = 0;

        try (Reader reader = new InputStreamReader(file.getInputStream());
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord row : parser) {
                try {
                    LocalDate date = LocalDate.parse(row.get("date"));
                    BigDecimal amount = new BigDecimal(row.get("amount"));
                    String vendorName = row.get("vendorName");
                    String description = row.isMapped("description") ? row.get("description") : null;

                    Expense saved = saveExpense(date, amount, vendorName, description, ExpenseSource.CSV);
                    savedCount++;
                    if (saved.isAnomaly()) {
                        anomalyCount++;
                    }
                } catch (Exception ex) {
                    skippedCount++;
                }
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to read CSV file", ex);
        }

        return CsvUploadResponse.builder()
                .savedCount(savedCount)
                .anomalyCount(anomalyCount)
                .skippedCount(skippedCount)
                .build();
    }

    private Expense saveExpense(LocalDate date,
                                BigDecimal amount,
                                String vendorName,
                                String description,
                                ExpenseSource source) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        Category category = categorizationService.resolveCategoryForVendor(vendorName);

        Expense expense = Expense.builder()
                .expenseDate(date)
                .amount(amount)
                .vendorName(vendorName)
                .description(description)
                .category(category)
                .anomaly(false)
                .source(source)
                .build();

        Expense saved = expenseRepository.save(expense);

        BigDecimal categoryAvg = expenseRepository
                .findAverageAmountByCategoryIdAndExpenseIdNot(category.getId(), saved.getId());

        if (categoryAvg != null && saved.getAmount().compareTo(categoryAvg.multiply(BigDecimal.valueOf(3))) > 0) {
            saved.setAnomaly(true);
            saved = expenseRepository.save(saved);
        }

        return saved;
    }

    public ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .date(expense.getExpenseDate())
                .amount(expense.getAmount())
                .vendorName(expense.getVendorName())
                .description(expense.getDescription())
                .category(expense.getCategory().getName())
                .anomaly(expense.isAnomaly())
                .source(expense.getSource())
                .build();
    }
}
