package com.example.expenseapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Structured JSON error response object")
public class ErrorResponse {

    @Schema(description = "Timestamp when the error occurred", example = "2026-09-25T20:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Error description or message", example = "Expense not found with id: 10")
    private String message;

    @Schema(description = "List of specific validation error messages", example = "[\"amount: Amount must be greater than 0\"]")
    private List<String> errors;
}
