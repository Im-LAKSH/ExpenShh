package com.example.expenseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response object containing monthly budget details and calculated spending metrics")
public class BudgetResponse {

    @Schema(description = "Unique budget ID", example = "1")
    private Long id;

    @Schema(description = "Target year", example = "2026")
    private Integer year;

    @Schema(description = "Target month", example = "9")
    private Integer month;

    @Schema(description = "Budget limit amount", example = "20000.00")
    private BigDecimal amount;

    @Schema(description = "Total spending recorded for this month", example = "12500.00")
    private BigDecimal totalSpent;

    @Schema(description = "Remaining available budget", example = "7500.00")
    private BigDecimal remainingBudget;

    @Schema(description = "Flag indicating whether total spending exceeded the budget", example = "false")
    private boolean budgetExceeded;

    @Schema(description = "Creation timestamp", example = "2026-09-25T21:46:00")
    private LocalDateTime createdAt;
}
