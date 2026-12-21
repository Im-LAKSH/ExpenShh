package com.example.expenseapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSettingsDto {
    private BigDecimal defaultMonthlyBudget;
    private BigDecimal yearlyBudgetTarget;
    private boolean carryoverEnabled;
    private Map<String, BigDecimal> categoryCaps;
    private String theme;
    private Boolean showSketches;
}
