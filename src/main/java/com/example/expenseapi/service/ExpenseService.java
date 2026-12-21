package com.example.expenseapi.service;

import com.example.expenseapi.dto.ExpenseRequest;
import com.example.expenseapi.dto.ExpenseResponse;
import com.example.expenseapi.entity.Category;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseService {

    ExpenseResponse createExpense(ExpenseRequest request);

    List<ExpenseResponse> getAllExpenses();

    ExpenseResponse getExpenseById(Long id);

    ExpenseResponse updateExpense(Long id, ExpenseRequest request);

    void deleteExpense(Long id);

    List<ExpenseResponse> getExpensesByCategory(Category category);

    List<ExpenseResponse> getExpensesByDateRange(LocalDate startDate, LocalDate endDate);

    List<ExpenseResponse> getExpensesByMonth(int year, int month);
}
