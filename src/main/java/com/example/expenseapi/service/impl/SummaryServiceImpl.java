package com.example.expenseapi.service.impl;

import com.example.expenseapi.dto.MonthlySummaryResponse;
import com.example.expenseapi.entity.Budget;
import com.example.expenseapi.entity.Category;
import com.example.expenseapi.repository.BudgetRepository;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.service.SummaryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SummaryServiceImpl implements SummaryService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final CurrentUser currentUser;

    public SummaryServiceImpl(
            ExpenseRepository expenseRepository,
            BudgetRepository budgetRepository,
            CurrentUser currentUser) {
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.currentUser = currentUser;
    }

    @Override
    public MonthlySummaryResponse getMonthlySummary(int year, int month) {
        validateYearAndMonth(year, month);
        Long userId = currentUser.requireUserId();

        BigDecimal totalSpent = expenseRepository.calculateTotalSpentByUserIdAndYearAndMonth(userId, year, month);
        if (totalSpent == null) {
            totalSpent = BigDecimal.ZERO;
        }

        long transactionCount = expenseRepository.countByUserIdAndYearAndMonth(userId, year, month);

        Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndYearAndMonth(userId, year, month);
        BigDecimal budgetAmount = budgetOpt.map(Budget::getAmount).orElse(BigDecimal.ZERO);

        BigDecimal remainingBudget = budgetAmount.subtract(totalSpent);
        boolean budgetExceeded = budgetOpt.isPresent() && totalSpent.compareTo(budgetAmount) > 0;

        Map<Category, BigDecimal> categorySpending = new EnumMap<>(Category.class);
        List<Object[]> results = expenseRepository.findCategorySpendingByUserIdAndYearAndMonth(userId, year, month);
        for (Object[] row : results) {
            Category category = (Category) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            categorySpending.put(category, amount);
        }

        return MonthlySummaryResponse.builder()
                .year(year)
                .month(month)
                .totalSpent(totalSpent)
                .budget(budgetAmount)
                .remainingBudget(remainingBudget)
                .budgetExceeded(budgetExceeded)
                .transactionCount(transactionCount)
                .categorySpending(categorySpending)
                .build();
    }

    private void validateYearAndMonth(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        if (year < 1900) {
            throw new IllegalArgumentException("Year must be valid (>= 1900)");
        }
    }
}
