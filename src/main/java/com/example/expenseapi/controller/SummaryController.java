package com.example.expenseapi.controller;

import com.example.expenseapi.dto.ErrorResponse;
import com.example.expenseapi.dto.MonthlySummaryResponse;
import com.example.expenseapi.service.SummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/summaries")
@Tag(name = "Monthly Spending Summary", description = "APIs for viewing monthly spending analytics and category breakdowns")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @Operation(summary = "Get monthly spending summary", description = "Calculates and returns total spending, remaining budget, budget exceeded status, transaction count, and category breakdown for a specific month.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Monthly summary retrieved successfully",
                    content = @Content(schema = @Schema(implementation = MonthlySummaryResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid year or month parameter",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{year}/{month}")
    public MonthlySummaryResponse getMonthlySummary(
            @Parameter(description = "Target year", example = "2026")
            @PathVariable int year,
            @Parameter(description = "Target month (1-12)", example = "9")
            @PathVariable int month) {
        return summaryService.getMonthlySummary(year, month);
    }
}
