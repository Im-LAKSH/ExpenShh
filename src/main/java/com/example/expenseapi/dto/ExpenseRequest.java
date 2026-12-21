package com.example.expenseapi.dto;

import com.example.expenseapi.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload for creating or updating an expense")
public class ExpenseRequest {

    @Schema(description = "Monetary amount of the expense", example = "4500.00")
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;

    @Schema(description = "Description or title of the expense", example = "Weekly Supermarket Shopping")
    @NotBlank(message = "Description must not be blank")
    private String description;

    @Schema(description = "Category of the expense", example = "FOOD")
    @NotNull(message = "Category is required")
    private Category category;

    @Schema(description = "Date when the expense occurred", example = "2026-09-15")
    @NotNull(message = "Expense date is required")
    private LocalDate expenseDate;
}
