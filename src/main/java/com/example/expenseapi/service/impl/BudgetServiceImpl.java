package com.example.expenseapi.service.impl;

import com.example.expenseapi.dto.BudgetRequest;
import com.example.expenseapi.dto.BudgetResponse;
import com.example.expenseapi.entity.Budget;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.exception.ResourceNotFoundException;
import com.example.expenseapi.repository.BudgetRepository;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.service.BudgetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final CurrentUser currentUser;

    public BudgetServiceImpl(
            BudgetRepository budgetRepository,
            ExpenseRepository expenseRepository,
            CurrentUser currentUser) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.currentUser = currentUser;
    }

    @Override
    public BudgetResponse createBudget(BudgetRequest request) {
        validateYearAndMonth(request.getYear(), request.getMonth());
        User user = currentUser.requireUserEntity();

        if (budgetRepository.existsByUserIdAndYearAndMonth(user.getId(), request.getYear(), request.getMonth())) {
            throw new IllegalArgumentException(
                    String.format("Budget already exists for year %d and month %d", request.getYear(), request.getMonth()));
        }

        Budget budget = Budget.builder()
                .user(user)
                .year(request.getYear())
                .month(request.getMonth())
                .amount(request.getAmount())
                .build();

        Budget savedBudget = budgetRepository.save(budget);
        return mapToResponse(user.getId(), savedBudget);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetByYearAndMonth(int year, int month) {
        validateYearAndMonth(year, month);
        Long userId = currentUser.requireUserId();
        Budget budget = budgetRepository.findByUserIdAndYearAndMonth(userId, year, month)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Budget not found for year %d and month %d", year, month)));

        return mapToResponse(userId, budget);
    }

    @Override
    public BudgetResponse updateBudget(int year, int month, BudgetRequest request) {
        validateYearAndMonth(year, month);
        Long userId = currentUser.requireUserId();
        Budget budget = budgetRepository.findByUserIdAndYearAndMonth(userId, year, month)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Budget not found for year %d and month %d", year, month)));

        budget.setAmount(request.getAmount());
        Budget updatedBudget = budgetRepository.save(budget);
        return mapToResponse(userId, updatedBudget);
    }

    @Override
    public void deleteBudget(int year, int month) {
        validateYearAndMonth(year, month);
        Long userId = currentUser.requireUserId();
        Budget budget = budgetRepository.findByUserIdAndYearAndMonth(userId, year, month)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Budget not found for year %d and month %d", year, month)));

        budgetRepository.delete(budget);
    }

    private BudgetResponse mapToResponse(Long userId, Budget budget) {
        BigDecimal totalSpent = expenseRepository.calculateTotalSpentByUserIdAndYearAndMonth(
                userId, budget.getYear(), budget.getMonth());
        if (totalSpent == null) {
            totalSpent = BigDecimal.ZERO;
        }

        BigDecimal remainingBudget = budget.getAmount().subtract(totalSpent);
        boolean budgetExceeded = totalSpent.compareTo(budget.getAmount()) > 0;

        return BudgetResponse.builder()
                .id(budget.getId())
                .year(budget.getYear())
                .month(budget.getMonth())
                .amount(budget.getAmount())
                .totalSpent(totalSpent)
                .remainingBudget(remainingBudget)
                .budgetExceeded(budgetExceeded)
                .createdAt(budget.getCreatedAt())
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
