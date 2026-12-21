package com.example.expenseapi.dto;

import com.example.expenseapi.entity.Category;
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
public class RecurringBillResponse {
    private Long id;
    private String name;
    private BigDecimal amount;
    private Category category;
    private Integer dueDay;
    private LocalDateTime createdAt;
}
