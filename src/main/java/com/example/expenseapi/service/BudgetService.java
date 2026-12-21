package com.example.expenseapi.service;

import com.example.expenseapi.dto.BudgetRequest;
import com.example.expenseapi.dto.BudgetResponse;

public interface BudgetService {

    BudgetResponse createBudget(BudgetRequest request);

    BudgetResponse getBudgetByYearAndMonth(int year, int month);

    BudgetResponse updateBudget(int year, int month, BudgetRequest request);

    void deleteBudget(int year, int month);
}
