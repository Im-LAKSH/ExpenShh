package com.example.expenseapi.controller;

import com.example.expenseapi.dto.BudgetRequest;
import com.example.expenseapi.dto.ExpenseRequest;
import com.example.expenseapi.dto.RegisterRequest;
import com.example.expenseapi.entity.Category;
import com.example.expenseapi.repository.BudgetRepository;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.repository.RecurringBillRepository;
import com.example.expenseapi.repository.UserRepository;
import com.example.expenseapi.repository.UserSessionRepository;
import com.example.expenseapi.repository.UserSettingsRepository;
import com.example.expenseapi.security.SessionAuthFilter;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class BudgetAndSummaryControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private BudgetRepository budgetRepository;
    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private RecurringBillRepository recurringBillRepository;
    @Autowired private UserSettingsRepository userSettingsRepository;
    @Autowired private UserSessionRepository sessionRepository;
    @Autowired private UserRepository userRepository;

    private Cookie authCookie;

    @BeforeEach
    void setUp() throws Exception {
        expenseRepository.deleteAll();
        budgetRepository.deleteAll();
        recurringBillRepository.deleteAll();
        userSettingsRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();

        RegisterRequest reg = RegisterRequest.builder()
                .fullName("Bob Test")
                .email("bob@test.example")
                .password("SecurePass1")
                .build();
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        authCookie = res.getResponse().getCookie(SessionAuthFilter.SESSION_COOKIE_NAME);
    }

    @Test
    @DisplayName("Budget creation and Monthly Summary calculation test")
    void budgetAndSummaryIntegrationTest() throws Exception {
        BudgetRequest budgetRequest = BudgetRequest.builder().year(2026).month(9).amount(new BigDecimal("1000.00")).build();
        mockMvc.perform(post("/api/budgets").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(budgetRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(1000.00))
                .andExpect(jsonPath("$.budgetExceeded", is(false)));

        ExpenseRequest exp1 = ExpenseRequest.builder().amount(new BigDecimal("400.00")).description("Supermarket").category(Category.FOOD).expenseDate(LocalDate.of(2026, 9, 10)).build();
        ExpenseRequest exp2 = ExpenseRequest.builder().amount(new BigDecimal("200.00")).description("Gas").category(Category.TRANSPORT).expenseDate(LocalDate.of(2026, 9, 15)).build();
        mockMvc.perform(post("/api/expenses").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(exp1))).andExpect(status().isCreated());
        mockMvc.perform(post("/api/expenses").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(exp2))).andExpect(status().isCreated());

        mockMvc.perform(get("/api/summaries/2026/9").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpent").value(600.00))
                .andExpect(jsonPath("$.remainingBudget").value(400.00))
                .andExpect(jsonPath("$.transactionCount", is(2)))
                .andExpect(jsonPath("$.categorySpending.FOOD").value(400.00));

        ExpenseRequest exp3 = ExpenseRequest.builder().amount(new BigDecimal("500.00")).description("Fine Dining").category(Category.FOOD).expenseDate(LocalDate.of(2026, 9, 28)).build();
        mockMvc.perform(post("/api/expenses").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(exp3))).andExpect(status().isCreated());

        mockMvc.perform(get("/api/budgets/2026/9").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpent").value(1100.00))
                .andExpect(jsonPath("$.remainingBudget").value(-100.00))
                .andExpect(jsonPath("$.budgetExceeded", is(true)));
    }
}
