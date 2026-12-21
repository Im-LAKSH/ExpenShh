package com.example.expenseapi.service.impl;

import com.example.expenseapi.dto.ExpenseRequest;
import com.example.expenseapi.dto.ExpenseResponse;
import com.example.expenseapi.entity.Category;
import com.example.expenseapi.entity.Expense;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.exception.ResourceNotFoundException;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.service.ExpenseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CurrentUser currentUser;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, CurrentUser currentUser) {
        this.expenseRepository = expenseRepository;
        this.currentUser = currentUser;
    }

    @Override
    public ExpenseResponse createExpense(ExpenseRequest request) {
        User user = currentUser.requireUserEntity();
        Expense expense = Expense.builder()
                .user(user)
                .amount(request.getAmount())
                .description(request.getDescription().trim())
                .category(request.getCategory())
                .expenseDate(request.getExpenseDate())
                .build();

        Expense savedExpense = expenseRepository.save(expense);
        return mapToResponse(savedExpense);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAllExpenses() {
        Long userId = currentUser.requireUserId();
        return expenseRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id) {
        Long userId = currentUser.requireUserId();
        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        return mapToResponse(expense);
    }

    @Override
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request) {
        Long userId = currentUser.requireUserId();
        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription().trim());
        expense.setCategory(request.getCategory());
        expense.setExpenseDate(request.getExpenseDate());

        Expense updatedExpense = expenseRepository.save(expense);
        return mapToResponse(updatedExpense);
    }

    @Override
    public void deleteExpense(Long id) {
        Long userId = currentUser.requireUserId();
        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        expenseRepository.delete(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByCategory(Category category) {
        Long userId = currentUser.requireUserId();
        return expenseRepository.findByUserIdAndCategory(userId, category).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate cannot be after endDate");
        }
        Long userId = currentUser.requireUserId();
        return expenseRepository.findByUserIdAndExpenseDateBetween(userId, startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByMonth(int year, int month) {
        validateYearAndMonth(year, month);
        Long userId = currentUser.requireUserId();
        return expenseRepository.findByUserIdAndYearAndMonth(userId, year, month).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ExpenseResponse mapToResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .description(expense.getDescription())
                .category(expense.getCategory())
                .expenseDate(expense.getExpenseDate())
                .createdAt(expense.getCreatedAt())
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
