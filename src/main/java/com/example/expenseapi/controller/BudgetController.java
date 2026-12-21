package com.example.expenseapi.controller;

import com.example.expenseapi.dto.BudgetRequest;
import com.example.expenseapi.dto.BudgetResponse;
import com.example.expenseapi.dto.ErrorResponse;
import com.example.expenseapi.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/budgets")
@Tag(name = "Budget Management", description = "APIs for setting, viewing, updating, and deleting monthly spending limits")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Operation(summary = "Create a monthly budget", description = "Creates a new monthly spending limit for a specific year and month.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Budget created successfully",
                    content = @Content(schema = @Schema(implementation = BudgetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload or budget already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse createBudget(@Valid @RequestBody BudgetRequest request) {
        return budgetService.createBudget(request);
    }

    @Operation(summary = "Get monthly budget", description = "Retrieves the spending limit and metrics for a specific year and month.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Budget found",
                    content = @Content(schema = @Schema(implementation = BudgetResponse.class))),
            @ApiResponse(responseCode = "404", description = "Budget not found for specified month",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{year}/{month}")
    public BudgetResponse getBudget(
            @Parameter(description = "Target year", example = "2026")
            @PathVariable int year,
            @Parameter(description = "Target month (1-12)", example = "9")
            @PathVariable int month) {
        return budgetService.getBudgetByYearAndMonth(year, month);
    }

    @Operation(summary = "Update monthly budget", description = "Updates the monthly budget limit for a specific year and month.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Budget updated successfully",
                    content = @Content(schema = @Schema(implementation = BudgetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Budget not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{year}/{month}")
    public BudgetResponse updateBudget(
            @Parameter(description = "Target year", example = "2026")
            @PathVariable int year,
            @Parameter(description = "Target month (1-12)", example = "9")
            @PathVariable int month,
            @Valid @RequestBody BudgetRequest request) {
        return budgetService.updateBudget(year, month, request);
    }

    @Operation(summary = "Delete monthly budget", description = "Removes a monthly budget record for a specific year and month.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Budget deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Budget not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{year}/{month}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBudget(
            @Parameter(description = "Target year", example = "2026")
            @PathVariable int year,
            @Parameter(description = "Target month (1-12)", example = "9")
            @PathVariable int month) {
        budgetService.deleteBudget(year, month);
    }
}
