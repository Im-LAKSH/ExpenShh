package com.example.expenseapi.service;

import com.example.expenseapi.dto.ExpenseRequest;
import com.example.expenseapi.dto.ExpenseResponse;
import com.example.expenseapi.entity.Category;
import com.example.expenseapi.entity.Expense;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.exception.ResourceNotFoundException;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.service.impl.ExpenseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private User sampleUser;
    private Expense sampleExpense;
    private ExpenseRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder().id(10L).email("alice@example.com").fullName("Alice").passwordHash("hash").build();
        lenient().when(currentUser.requireUserId()).thenReturn(10L);
        lenient().when(currentUser.requireUserEntity()).thenReturn(sampleUser);

        sampleRequest = ExpenseRequest.builder()
                .amount(new BigDecimal("150.00"))
                .description("Groceries")
                .category(Category.FOOD)
                .expenseDate(LocalDate.of(2026, 9, 25))
                .build();

        sampleExpense = Expense.builder()
                .id(1L)
                .user(sampleUser)
                .amount(new BigDecimal("150.00"))
                .description("Groceries")
                .category(Category.FOOD)
                .expenseDate(LocalDate.of(2026, 9, 25))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create an expense scoped to current user")
    void createExpense_Success() {
        when(expenseRepository.save(any(Expense.class))).thenReturn(sampleExpense);
        ExpenseResponse response = expenseService.createExpense(sampleRequest);
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getAmount()).isEqualTo(new BigDecimal("150.00"));
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("Should return expense by ID when owned by current user")
    void getExpenseById_Found() {
        when(expenseRepository.findByIdAndUserId(1L, 10L)).thenReturn(Optional.of(sampleExpense));
        ExpenseResponse response = expenseService.getExpenseById(1L);
        assertThat(response.getDescription()).isEqualTo("Groceries");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when expense not found or belongs to another user")
    void getExpenseById_NotFound() {
        when(expenseRepository.findByIdAndUserId(999L, 10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> expenseService.getExpenseById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Expense not found with id: 999");
    }

    @Test
    @DisplayName("Should update existing owned expense")
    void updateExpense_Success() {
        when(expenseRepository.findByIdAndUserId(1L, 10L)).thenReturn(Optional.of(sampleExpense));
        when(expenseRepository.save(any(Expense.class))).thenReturn(sampleExpense);
        ExpenseRequest updateRequest = ExpenseRequest.builder()
                .amount(new BigDecimal("200.00"))
                .description("Supermarket Groceries")
                .category(Category.FOOD)
                .expenseDate(LocalDate.of(2026, 9, 25))
                .build();
        ExpenseResponse response = expenseService.updateExpense(1L, updateRequest);
        assertThat(response).isNotNull();
        verify(expenseRepository).save(sampleExpense);
    }

    @Test
    @DisplayName("Should delete existing owned expense")
    void deleteExpense_Success() {
        when(expenseRepository.findByIdAndUserId(1L, 10L)).thenReturn(Optional.of(sampleExpense));
        expenseService.deleteExpense(1L);
        verify(expenseRepository).delete(sampleExpense);
    }

    @Test
    @DisplayName("Should filter expenses by category for current user")
    void getExpensesByCategory_Success() {
        when(expenseRepository.findByUserIdAndCategory(10L, Category.FOOD)).thenReturn(List.of(sampleExpense));
        List<ExpenseResponse> results = expenseService.getExpensesByCategory(Category.FOOD);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCategory()).isEqualTo(Category.FOOD);
    }
}
