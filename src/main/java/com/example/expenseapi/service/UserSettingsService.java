package com.example.expenseapi.service;

import com.example.expenseapi.dto.UserSettingsDto;
import com.example.expenseapi.entity.Category;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.entity.UserSettings;
import com.example.expenseapi.repository.UserSettingsRepository;
import com.example.expenseapi.security.CurrentUser;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional
public class UserSettingsService {

    private final UserSettingsRepository settingsRepository;
    private final CurrentUser currentUser;
    private final ObjectMapper objectMapper;

    public UserSettingsService(
            UserSettingsRepository settingsRepository,
            CurrentUser currentUser,
            ObjectMapper objectMapper) {
        this.settingsRepository = settingsRepository;
        this.currentUser = currentUser;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public UserSettingsDto getMySettings() {
        Long userId = currentUser.requireUserId();
        UserSettings settings = settingsRepository.findByUserId(userId).orElse(null);
        if (settings == null) {
            return UserSettingsDto.builder()
                    .carryoverEnabled(false)
                    .categoryCaps(Map.of())
                    .theme("light")
                    .showSketches(true)
                    .build();
        }
        return toDto(settings);
    }

    public UserSettingsDto updateMySettings(UserSettingsDto dto) {
        User user = currentUser.requireUserEntity();
        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseGet(() -> UserSettings.builder().user(user).build());

        if (dto.getDefaultMonthlyBudget() != null && dto.getDefaultMonthlyBudget().compareTo(BigDecimal.ZERO) <= 0) {
            settings.setDefaultMonthlyBudget(null);
        } else {
            settings.setDefaultMonthlyBudget(dto.getDefaultMonthlyBudget());
        }

        if (dto.getYearlyBudgetTarget() != null && dto.getYearlyBudgetTarget().compareTo(BigDecimal.ZERO) <= 0) {
            settings.setYearlyBudgetTarget(null);
        } else {
            settings.setYearlyBudgetTarget(dto.getYearlyBudgetTarget());
        }

        settings.setCarryoverEnabled(dto.isCarryoverEnabled());

        if (dto.getCategoryCaps() != null) {
            Map<String, BigDecimal> sanitized = new LinkedHashMap<>();
            dto.getCategoryCaps().forEach((k, v) -> {
                try {
                    Category cat = Category.valueOf(k.trim().toUpperCase());
                    if (v != null && v.compareTo(BigDecimal.ZERO) > 0) {
                        sanitized.put(cat.name(), v);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Ignore unknown category keys safely
                }
            });
            try {
                settings.setCategoryCapsJson(objectMapper.writeValueAsString(sanitized));
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid category caps format");
            }
        }

        if (dto.getTheme() != null && (dto.getTheme().equals("light") || dto.getTheme().equals("dark"))) {
            settings.setTheme(dto.getTheme());
        }
        if (dto.getShowSketches() != null) {
            settings.setShowSketches(dto.getShowSketches());
        }

        UserSettings saved = settingsRepository.save(settings);
        return toDto(saved);
    }

    private UserSettingsDto toDto(UserSettings settings) {
        Map<String, BigDecimal> caps = Map.of();
        if (settings.getCategoryCapsJson() != null && !settings.getCategoryCapsJson().isBlank()) {
            try {
                caps = objectMapper.readValue(settings.getCategoryCapsJson(), new TypeReference<>() {});
            } catch (Exception ignored) {
                caps = Map.of();
            }
        }
        return UserSettingsDto.builder()
                .defaultMonthlyBudget(settings.getDefaultMonthlyBudget())
                .yearlyBudgetTarget(settings.getYearlyBudgetTarget())
                .carryoverEnabled(settings.isCarryoverEnabled())
                .categoryCaps(caps)
                .theme(settings.getTheme())
                .showSketches(settings.isShowSketches())
                .build();
    }
}
