package com.example.expenseapi.service;

import com.example.expenseapi.dto.BudgetRequest;
import com.example.expenseapi.dto.BudgetResponse;
import com.example.expenseapi.entity.Budget;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.exception.ResourceNotFoundException;
import com.example.expenseapi.repository.BudgetRepository;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.service.impl.BudgetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private BudgetServiceImpl budgetService;

    private User sampleUser;
    private Budget sampleBudget;
    private BudgetRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder().id(10L).email("alice@example.com").fullName("Alice").passwordHash("hash").build();
        lenient().when(currentUser.requireUserId()).thenReturn(10L);
        lenient().when(currentUser.requireUserEntity()).thenReturn(sampleUser);

        sampleRequest = BudgetRequest.builder()
                .year(2026)
                .month(9)
                .amount(new BigDecimal("1000.00"))
                .build();

        sampleBudget = Budget.builder()
                .id(1L)
                .user(sampleUser)
                .year(2026)
                .month(9)
                .amount(new BigDecimal("1000.00"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create budget and calculate remaining budget correctly")
    void createBudget_Success() {
        when(budgetRepository.existsByUserIdAndYearAndMonth(10L, 2026, 9)).thenReturn(false);
        when(budgetRepository.save(any(Budget.class))).thenReturn(sampleBudget);
        when(expenseRepository.calculateTotalSpentByUserIdAndYearAndMonth(10L, 2026, 9)).thenReturn(new BigDecimal("400.00"));

        BudgetResponse response = budgetService.createBudget(sampleRequest);

        assertThat(response.getAmount()).isEqualTo(new BigDecimal("1000.00"));
        assertThat(response.getTotalSpent()).isEqualTo(new BigDecimal("400.00"));
        assertThat(response.getRemainingBudget()).isEqualTo(new BigDecimal("600.00"));
        assertThat(response.isBudgetExceeded()).isFalse();
    }

    @Test
    @DisplayName("Should flag budgetExceeded as true when total spent exceeds budget")
    void budgetExceeded_True() {
        when(budgetRepository.findByUserIdAndYearAndMonth(10L, 2026, 9)).thenReturn(Optional.of(sampleBudget));
        when(expenseRepository.calculateTotalSpentByUserIdAndYearAndMonth(10L, 2026, 9)).thenReturn(new BigDecimal("1200.00"));

        BudgetResponse response = budgetService.getBudgetByYearAndMonth(2026, 9);

        assertThat(response.getTotalSpent()).isEqualTo(new BigDecimal("1200.00"));
        assertThat(response.getRemainingBudget()).isEqualTo(new BigDecimal("-200.00"));
        assertThat(response.isBudgetExceeded()).isTrue();
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent budget")
    void getBudget_NotFound() {
        when(budgetRepository.findByUserIdAndYearAndMonth(10L, 2026, 9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.getBudgetByYearAndMonth(2026, 9))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Budget not found for year 2026 and month 9");
    }
}
