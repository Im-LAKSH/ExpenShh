package com.example.expenseapi.controller;

import com.example.expenseapi.dto.BudgetRequest;
import com.example.expenseapi.dto.ChangePasswordRequest;
import com.example.expenseapi.dto.DeleteAccountRequest;
import com.example.expenseapi.dto.ExpenseRequest;
import com.example.expenseapi.dto.LoginRequest;
import com.example.expenseapi.dto.RecurringBillRequest;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class SecurityAndIsolationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private BudgetRepository budgetRepository;
    @Autowired private RecurringBillRepository recurringBillRepository;
    @Autowired private UserSettingsRepository userSettingsRepository;
    @Autowired private UserSessionRepository sessionRepository;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void cleanDb() {
        expenseRepository.deleteAll();
        budgetRepository.deleteAll();
        recurringBillRepository.deleteAll();
        userSettingsRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();
    }

    private Cookie registerUser(String name, String email, String password) throws Exception {
        RegisterRequest req = RegisterRequest.builder().fullName(name).email(email).password(password).build();
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return res.getResponse().getCookie(SessionAuthFilter.SESSION_COOKIE_NAME);
    }

    @Test
    @DisplayName("Unauthenticated requests to private APIs and Swagger UI must return 401")
    void unauthenticatedRequestsBlocked() throws Exception {
        mockMvc.perform(get("/api/expenses")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/budgets/2026/9")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/summaries/2026/9")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/settings")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/recurring-bills")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/swagger-ui.html")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Users are strictly isolated from each other's expenses, budgets, and recurring bills")
    void strictPerUserIsolation() throws Exception {
        Cookie alice = registerUser("Alice", "alice@ex.com", "AlicePass1");
        Cookie bob = registerUser("Bob", "bob@ex.com", "BobPass123");

        // Alice creates expense, budget, recurring bill
        ExpenseRequest expReq = ExpenseRequest.builder().amount(new BigDecimal("500.00")).description("Alice Private").category(Category.FOOD).expenseDate(LocalDate.of(2026, 9, 10)).build();
        String aliceExpJson = mockMvc.perform(post("/api/expenses").cookie(alice).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(expReq)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long aliceExpId = objectMapper.readTree(aliceExpJson).get("id").asLong();

        BudgetRequest budReq = BudgetRequest.builder().year(2026).month(9).amount(new BigDecimal("5000.00")).build();
        mockMvc.perform(post("/api/budgets").cookie(alice).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(budReq)))
                .andExpect(status().isCreated());

        RecurringBillRequest billReq = RecurringBillRequest.builder().name("Alice Rent").amount(new BigDecimal("12000.00")).category(Category.BILLS).dueDay(1).build();
        mockMvc.perform(post("/api/recurring-bills").cookie(alice).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(billReq)))
                .andExpect(status().isCreated());

        // Bob sees NOTHING of Alice's data
        mockMvc.perform(get("/api/expenses").cookie(bob)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/recurring-bills").cookie(bob)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/summaries/2026/9").cookie(bob)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpent").value(0))
                .andExpect(jsonPath("$.budget").value(0));

        // Bob gets 404 (NOT 200 or 403) trying to read/modify/delete Alice's expense ID (anti-IDOR & anti-enumeration)
        mockMvc.perform(get("/api/expenses/" + aliceExpId).cookie(bob)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/expenses/" + aliceExpId).cookie(bob).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(expReq)))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/expenses/" + aliceExpId).cookie(bob).with(csrf())).andExpect(status().isNotFound());

        // Bob CAN create his own budget for the exact same year/month
        mockMvc.perform(post("/api/budgets").cookie(bob).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(BudgetRequest.builder().year(2026).month(9).amount(new BigDecimal("8000.00")).build())))
                .andExpect(status().isCreated());

        // Alice's expense is still intact
        mockMvc.perform(get("/api/expenses/" + aliceExpId).cookie(alice)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Brute force protection locks account after 5 failed logins")
    void bruteForceLockout() throws Exception {
        registerUser("Carol", "carol@ex.com", "CarolPass1");
        LoginRequest bad = LoginRequest.builder().email("carol@ex.com").password("WrongPass9").build();
        String badJson = objectMapper.writeValueAsString(bad);

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(badJson))
                    .andExpect(status().isUnauthorized());
        }

        // Even the CORRECT password is blocked while locked
        LoginRequest good = LoginRequest.builder().email("carol@ex.com").password("CarolPass1").build();
        mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(good)))
                .andExpect(status().isLocked());
    }

    @Test
    @DisplayName("Password change revokes other sessions and account deletion wipes all user rows")
    void passwordChangeAndAccountDeletion() throws Exception {
        Cookie session1 = registerUser("Dave", "dave@ex.com", "DavePass1");
        MvcResult login2 = mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(LoginRequest.builder().email("dave@ex.com").password("DavePass1").build())))
                .andExpect(status().isOk()).andReturn();
        Cookie session2 = login2.getResponse().getCookie(SessionAuthFilter.SESSION_COOKIE_NAME);

        // Session 2 changes password -> Session 1 must be revoked immediately
        ChangePasswordRequest cp = ChangePasswordRequest.builder().currentPassword("DavePass1").newPassword("NewDavePass2").build();
        mockMvc.perform(post("/api/auth/change-password").cookie(session2).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(cp)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me").cookie(session1)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me").cookie(session2)).andExpect(status().isOk());

        // Session 2 deletes account with password confirmation -> everything wiped
        mockMvc.perform(post("/api/expenses").cookie(session2).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ExpenseRequest.builder().amount(new BigDecimal("42.00")).description("Tea").category(Category.FOOD).expenseDate(LocalDate.of(2026, 9, 1)).build())))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/auth/account").cookie(session2).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(DeleteAccountRequest.builder().password("NewDavePass2").build())))
                .andExpect(status().isNoContent());

        assertThat(userRepository.count()).isZero();
        assertThat(expenseRepository.count()).isZero();
        assertThat(sessionRepository.count()).isZero();
        assertThat(userSettingsRepository.count()).isZero();
    }

    @Test
    @DisplayName("Expired sessions are rejected and individual session revocation works")
    void expiredAndRevokedSessionsRejected() throws Exception {
        Cookie session1 = registerUser("Eve", "eve@ex.com", "EvePass12");
        MvcResult login2 = mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(LoginRequest.builder().email("eve@ex.com").password("EvePass12").build())))
                .andExpect(status().isOk()).andReturn();
        Cookie session2 = login2.getResponse().getCookie(SessionAuthFilter.SESSION_COOKIE_NAME);

        // Revoke session1 individually from session2
        String sessionsJson = mockMvc.perform(get("/api/auth/sessions").cookie(session2))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var sessionsNode = objectMapper.readTree(sessionsJson);
        Long nonCurrentId = null;
        for (var node : sessionsNode) {
            if (!node.get("current").asBoolean()) {
                nonCurrentId = node.get("id").asLong();
                break;
            }
        }
        assertThat(nonCurrentId).isNotNull();

        mockMvc.perform(delete("/api/auth/sessions/" + nonCurrentId).cookie(session2).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me").cookie(session1)).andExpect(status().isUnauthorized());

        // Expire session2 in DB -> must be rejected with 401
        var active = sessionRepository.findAll().get(0);
        active.setExpiresAt(java.time.LocalDateTime.now().minusMinutes(1));
        sessionRepository.save(active);

        mockMvc.perform(get("/api/auth/me").cookie(session2)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Locked account unlocks automatically once lockedUntil passes")
    void accountUnlocksAfterLockoutWindow() throws Exception {
        registerUser("Frank", "frank@ex.com", "FrankPass1");
        String badJson = objectMapper.writeValueAsString(LoginRequest.builder().email("frank@ex.com").password("WrongPass9").build());
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(badJson))
                    .andExpect(status().isUnauthorized());
        }
        var user = userRepository.findByEmailIgnoreCase("frank@ex.com").orElseThrow();
        user.setLockedUntil(java.time.LocalDateTime.now().minusMinutes(1));
        userRepository.save(user);

        String goodJson = objectMapper.writeValueAsString(LoginRequest.builder().email("frank@ex.com").password("FrankPass1").build());
        mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(goodJson))
                .andExpect(status().isOk());
    }
}
