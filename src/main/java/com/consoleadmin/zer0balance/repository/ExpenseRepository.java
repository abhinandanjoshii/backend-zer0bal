package com.consoleadmin.zer0balance.repository;

import com.consoleadmin.zer0balance.model.Expense;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByExpenseDateBetween(LocalDate startDate, LocalDate endDate);

    List<Expense> findByExpenseDateBetweenAndAnomalyTrue(LocalDate startDate, LocalDate endDate);

    @Query("""
            SELECT e.category.name, SUM(e.amount)
            FROM Expense e
            WHERE e.expenseDate BETWEEN :startDate AND :endDate
            GROUP BY e.category.name
            ORDER BY SUM(e.amount) DESC
            """)
    List<Object[]> findMonthlyCategoryTotals(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT e.vendorName, SUM(e.amount)
            FROM Expense e
            WHERE e.expenseDate BETWEEN :startDate AND :endDate
            GROUP BY e.vendorName
            ORDER BY SUM(e.amount) DESC
            """)
    List<Object[]> findTopVendorsBySpend(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         Pageable pageable);

    @Query("""
            SELECT AVG(e.amount)
            FROM Expense e
            WHERE e.category.id = :categoryId
              AND e.id <> :expenseId
            """)
    BigDecimal findAverageAmountByCategoryIdAndExpenseIdNot(@Param("categoryId") Long categoryId,
                                                            @Param("expenseId") Long expenseId);
}
