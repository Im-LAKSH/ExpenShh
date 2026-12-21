package com.example.expenseapi.service;

import com.example.expenseapi.dto.ChangePasswordRequest;
import com.example.expenseapi.dto.DeleteAccountRequest;
import com.example.expenseapi.dto.LoginRequest;
import com.example.expenseapi.dto.RegisterRequest;
import com.example.expenseapi.dto.SessionInfoResponse;
import com.example.expenseapi.dto.UserResponse;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.entity.UserSession;
import com.example.expenseapi.entity.UserSettings;
import com.example.expenseapi.exception.AccountLockedException;
import com.example.expenseapi.exception.ConflictException;
import com.example.expenseapi.exception.ResourceNotFoundException;
import com.example.expenseapi.exception.UnauthorizedException;
import com.example.expenseapi.repository.BudgetRepository;
import com.example.expenseapi.repository.ExpenseRepository;
import com.example.expenseapi.repository.RecurringBillRepository;
import com.example.expenseapi.repository.UserRepository;
import com.example.expenseapi.repository.UserSessionRepository;
import com.example.expenseapi.repository.UserSettingsRepository;
import com.example.expenseapi.security.AuthenticatedUser;
import com.example.expenseapi.security.CurrentUser;
import com.example.expenseapi.security.SessionAuthFilter;
import com.example.expenseapi.security.TokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final UserSessionRepository sessionRepository;
    private final UserSettingsRepository settingsRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringBillRepository recurringBillRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    // Pre-computed dummy hash for timing-safe unknown-email checks
    private final String dummyHash;

    @Value("${app.security.cookie-secure:false}")
    private boolean cookieSecure;

    @Value("${app.security.session-days:14}")
    private long sessionDays;

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lockout-minutes:15}")
    private long lockoutMinutes;

    public AuthService(
            UserRepository userRepository,
            UserSessionRepository sessionRepository,
            UserSettingsRepository settingsRepository,
            ExpenseRepository expenseRepository,
            BudgetRepository budgetRepository,
            RecurringBillRepository recurringBillRepository,
            PasswordEncoder passwordEncoder,
            CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.settingsRepository = settingsRepository;
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.recurringBillRepository = recurringBillRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUser = currentUser;
        this.dummyHash = passwordEncoder.encode("timing-defense-placeholder-9f8e7d6c");
    }

    public UserResponse register(RegisterRequest request, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = User.builder()
                .email(email)
                .fullName(request.getFullName().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .failedLoginAttempts(0)
                .build();
        User saved = userRepository.save(user);

        // Initialize default user settings row
        settingsRepository.save(UserSettings.builder().user(saved).build());

        createSessionAndSetCookie(saved, httpReq, httpRes);
        return toResponse(saved);
    }

    @Transactional(noRollbackFor = {UnauthorizedException.class, AccountLockedException.class})
    public UserResponse login(LoginRequest request, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);

        if (user == null) {
            // Equalize timing to avoid email enumeration
            passwordEncoder.matches(request.getPassword(), dummyHash);
            throw new UnauthorizedException("Invalid email or password");
        }

        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            throw new AccountLockedException("Account temporarily locked due to too many failed attempts. Please try again later.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= maxFailedAttempts) {
                user.setLockedUntil(now.plusMinutes(lockoutMinutes));
                user.setFailedLoginAttempts(0);
            }
            userRepository.save(user);
            throw new UnauthorizedException("Invalid email or password");
        }

        // Successful login: reset lockout counters & purge stale sessions opportunistically
        if (user.getFailedLoginAttempts() > 0 || user.getLockedUntil() != null) {
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
            userRepository.save(user);
        }
        sessionRepository.deleteExpired(now);

        createSessionAndSetCookie(user, httpReq, httpRes);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getMe() {
        User user = currentUser.requireUserEntity();
        return toResponse(user);
    }

    public void logout(HttpServletResponse httpRes) {
        AuthenticatedUser principal = currentUser.requirePrincipal();
        sessionRepository.findByTokenHash(principal.sessionTokenHash())
                .ifPresent(sessionRepository::delete);
        clearSessionCookie(httpRes);
    }

    public void logoutAll(HttpServletResponse httpRes) {
        Long userId = currentUser.requireUserId();
        sessionRepository.deleteAllByUserId(userId);
        clearSessionCookie(httpRes);
    }

    @Transactional(readOnly = true)
    public List<SessionInfoResponse> listSessions() {
        AuthenticatedUser principal = currentUser.requirePrincipal();
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(principal.userId()).stream()
                .filter(s -> s.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(s -> SessionInfoResponse.builder()
                        .id(s.getId())
                        .userAgent(s.getUserAgent())
                        .createdAt(s.getCreatedAt())
                        .expiresAt(s.getExpiresAt())
                        .current(s.getTokenHash().equals(principal.sessionTokenHash()))
                        .build())
                .toList();
    }

    public void revokeSession(Long sessionId, HttpServletResponse httpRes) {
        AuthenticatedUser principal = currentUser.requirePrincipal();
        UserSession session = sessionRepository.findByIdAndUserId(sessionId, principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        boolean isCurrent = session.getTokenHash().equals(principal.sessionTokenHash());
        sessionRepository.delete(session);
        if (isCurrent) {
            clearSessionCookie(httpRes);
        }
    }

    public void changePassword(ChangePasswordRequest request) {
        AuthenticatedUser principal = currentUser.requirePrincipal();
        User user = currentUser.requireUserEntity();

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from your current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all other devices' sessions immediately
        sessionRepository.deleteOtherSessions(principal.userId(), principal.sessionTokenHash());
    }

    public void deleteAccount(DeleteAccountRequest request, HttpServletResponse httpRes) {
        User user = currentUser.requireUserEntity();
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Password is incorrect");
        }
        Long userId = user.getId();
        expenseRepository.deleteByUserId(userId);
        budgetRepository.deleteByUserId(userId);
        recurringBillRepository.deleteByUserId(userId);
        settingsRepository.deleteByUserId(userId);
        sessionRepository.deleteAllByUserId(userId);
        userRepository.delete(user);
        clearSessionCookie(httpRes);
    }

    private void createSessionAndSetCookie(User user, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String rawToken = TokenUtils.generateToken();
        String tokenHash = TokenUtils.sha256Hex(rawToken);
        String ua = httpReq.getHeader(HttpHeaders.USER_AGENT);
        if (ua != null && ua.length() > 255) {
            ua = ua.substring(0, 255);
        }

        UserSession session = UserSession.builder()
                .user(user)
                .tokenHash(tokenHash)
                .userAgent(ua)
                .expiresAt(LocalDateTime.now().plusDays(sessionDays))
                .build();
        sessionRepository.save(session);

        ResponseCookie cookie = ResponseCookie.from(SessionAuthFilter.SESSION_COOKIE_NAME, rawToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(sessionDays))
                .build();
        httpRes.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearSessionCookie(HttpServletResponse httpRes) {
        ResponseCookie cookie = ResponseCookie.from(SessionAuthFilter.SESSION_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        httpRes.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
