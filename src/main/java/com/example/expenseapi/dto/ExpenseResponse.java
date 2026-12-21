package com.example.expenseapi.dto;

import com.example.expenseapi.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response object representing expense details")
public class ExpenseResponse {

    @Schema(description = "Unique expense ID", example = "1")
    private Long id;

    @Schema(description = "Monetary amount", example = "4500.00")
    private BigDecimal amount;

    @Schema(description = "Expense description", example = "Weekly Supermarket Shopping")
    private String description;

    @Schema(description = "Expense category", example = "FOOD")
    private Category category;

    @Schema(description = "Transaction date", example = "2026-09-15")
    private LocalDate expenseDate;

    @Schema(description = "Creation timestamp", example = "2026-09-25T21:45:00")
    private LocalDateTime createdAt;
}
