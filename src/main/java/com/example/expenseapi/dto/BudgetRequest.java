package com.example.expenseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload for setting or updating a monthly budget")
public class BudgetRequest {

    @Schema(description = "Target year", example = "2026")
    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be valid")
    private Integer year;

    @Schema(description = "Target month (1 to 12)", example = "9")
    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private Integer month;

    @Schema(description = "Monthly spending limit threshold", example = "20000.00")
    @NotNull(message = "Budget amount is required")
    @Positive(message = "Budget amount must be greater than 0")
    private BigDecimal amount;
}
