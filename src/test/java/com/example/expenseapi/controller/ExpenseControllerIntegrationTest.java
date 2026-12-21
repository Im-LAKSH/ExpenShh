package com.example.expenseapi.controller;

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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class ExpenseControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private BudgetRepository budgetRepository;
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
                .fullName("Alice Test")
                .email("alice@test.example")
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
    @DisplayName("POST /api/expenses - Should create expense successfully")
    void createExpense_Success() throws Exception {
        ExpenseRequest request = ExpenseRequest.builder()
                .amount(new BigDecimal("250.50"))
                .description("Flight ticket")
                .category(Category.TRANSPORT)
                .expenseDate(LocalDate.of(2026, 9, 20))
                .build();

        mockMvc.perform(post("/api/expenses")
                        .cookie(authCookie).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.amount", is(250.50)))
                .andExpect(jsonPath("$.description", is("Flight ticket")))
                .andExpect(jsonPath("$.category", is("TRANSPORT")))
                .andExpect(jsonPath("$.expenseDate", is("2026-09-20")));
    }

    @Test
    @DisplayName("POST /api/expenses - Should fail validation on blank description & negative amount")
    void createExpense_ValidationFailure() throws Exception {
        ExpenseRequest request = ExpenseRequest.builder()
                .amount(new BigDecimal("-50.00"))
                .description("   ")
                .category(Category.OTHER)
                .expenseDate(LocalDate.of(2026, 9, 20))
                .build();

        mockMvc.perform(post("/api/expenses")
                        .cookie(authCookie).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @DisplayName("GET /api/expenses/{id} - Should return 404 when expense does not exist")
    void getExpenseById_NotFound() throws Exception {
        mockMvc.perform(get("/api/expenses/99999").cookie(authCookie))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Expense not found with id: 99999")));
    }

    @Test
    @DisplayName("GET /api/expenses/category/{category} - Should filter expenses by category")
    void getExpensesByCategory() throws Exception {
        ExpenseRequest req1 = ExpenseRequest.builder().amount(new BigDecimal("100.00")).description("Dinner").category(Category.FOOD).expenseDate(LocalDate.of(2026, 9, 21)).build();
        ExpenseRequest req2 = ExpenseRequest.builder().amount(new BigDecimal("50.00")).description("Bus pass").category(Category.TRANSPORT).expenseDate(LocalDate.of(2026, 9, 22)).build();

        mockMvc.perform(post("/api/expenses").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req1)));
        mockMvc.perform(post("/api/expenses").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req2)));

        mockMvc.perform(get("/api/expenses/category/FOOD").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description", is("Dinner")));
    }

    @Test
    @DisplayName("DELETE /api/expenses/{id} - Should delete expense")
    void deleteExpense_Success() throws Exception {
        ExpenseRequest request = ExpenseRequest.builder().amount(new BigDecimal("30.00")).description("Coffee").category(Category.FOOD).expenseDate(LocalDate.of(2026, 9, 23)).build();
        String responseStr = mockMvc.perform(post("/api/expenses").cookie(authCookie).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(responseStr).get("id").asLong();
        mockMvc.perform(delete("/api/expenses/" + id).cookie(authCookie).with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/expenses/" + id).cookie(authCookie)).andExpect(status().isNotFound());
    }
}
