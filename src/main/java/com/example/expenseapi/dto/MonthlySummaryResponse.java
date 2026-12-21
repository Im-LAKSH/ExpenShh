package com.example.expenseapi.dto;

import com.example.expenseapi.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Response object containing detailed monthly financial summary and category breakdown")
public class MonthlySummaryResponse {

    @Schema(description = "Target year", example = "2026")
    private Integer year;

    @Schema(description = "Target month", example = "9")
    private Integer month;

    @Schema(description = "Total spending recorded for the month", example = "12500.00")
    private BigDecimal totalSpent;

    @Schema(description = "Configured budget amount for the month", example = "20000.00")
    private BigDecimal budget;

    @Schema(description = "Remaining available budget", example = "7500.00")
    private BigDecimal remainingBudget;

    @Schema(description = "Flag indicating whether total spending exceeded budget", example = "false")
    private boolean budgetExceeded;

    @Schema(description = "Total number of transactions in the month", example = "24")
    private long transactionCount;

    @Schema(description = "Spending breakdown grouped by category")
    private Map<Category, BigDecimal> categorySpending;
}
