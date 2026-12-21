package com.example.expenseapi.service;

import com.example.expenseapi.dto.MonthlySummaryResponse;

public interface SummaryService {

    MonthlySummaryResponse getMonthlySummary(int year, int month);
}
