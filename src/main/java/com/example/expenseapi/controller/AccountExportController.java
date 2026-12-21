package com.example.expenseapi.controller;

import com.example.expenseapi.dto.BudgetResponse;
import com.example.expenseapi.dto.ExpenseResponse;
import com.example.expenseapi.dto.RecurringBillResponse;
import com.example.expenseapi.dto.UserResponse;
import com.example.expenseapi.dto.UserSettingsDto;
import com.example.expenseapi.repository.BudgetRepository;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.service.AuthService;
import com.example.expenseapi.service.ExpenseService;
import com.example.expenseapi.service.RecurringBillService;
import com.example.expenseapi.service.UserSettingsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountExportController {

    private final AuthService authService;
    private final ExpenseService expenseService;
    private final RecurringBillService recurringBillService;
    private final UserSettingsService userSettingsService;
    private final BudgetRepository budgetRepository;
    private final CurrentUser currentUser;

    public AccountExportController(
            AuthService authService,
            ExpenseService expenseService,
            RecurringBillService recurringBillService,
            UserSettingsService userSettingsService,
            BudgetRepository budgetRepository,
            CurrentUser currentUser) {
        this.authService = authService;
        this.expenseService = expenseService;
        this.recurringBillService = recurringBillService;
        this.userSettingsService = userSettingsService;
        this.budgetRepository = budgetRepository;
        this.currentUser = currentUser;
    }

    @GetMapping("/export")
    public ResponseEntity<Map<String, Object>> exportAllMyData() {
        Long userId = currentUser.requireUserId();
        UserResponse profile = authService.getMe();
        UserSettingsDto settings = userSettingsService.getMySettings();
        List<ExpenseResponse> expenses = expenseService.getAllExpenses();
        List<RecurringBillResponse> recurringBills = recurringBillService.listBills();
        List<BudgetResponse> budgets = budgetRepository.findByUserId(userId).stream()
                .map(b -> BudgetResponse.builder()
                        .id(b.getId())
                        .year(b.getYear())
                        .month(b.getMonth())
                        .amount(b.getAmount())
                        .createdAt(b.getCreatedAt())
                        .build())
                .toList();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("exportedAt", Instant.now().toString());
        payload.put("account", profile);
        payload.put("settings", settings);
        payload.put("budgets", budgets);
        payload.put("recurringBills", recurringBills);
        payload.put("expenses", expenses);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expencc-my-data.json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload);
    }
}
