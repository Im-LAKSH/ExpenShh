package com.example.expenseapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
    name = "user_settings",
    uniqueConstraints = @UniqueConstraint(name = "uk_settings_user", columnNames = {"user_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "default_monthly_budget", precision = 10, scale = 2)
    private BigDecimal defaultMonthlyBudget;

    @Column(name = "yearly_budget_target", precision = 12, scale = 2)
    private BigDecimal yearlyBudgetTarget;

    @Column(name = "carryover_enabled", nullable = false)
    @Builder.Default
    private boolean carryoverEnabled = false;

    @Column(name = "category_caps_json", columnDefinition = "TEXT")
    private String categoryCapsJson;

    @Column(name = "theme", length = 16, nullable = false)
    @Builder.Default
    private String theme = "light";

    @Column(name = "show_sketches", nullable = false)
    @Builder.Default
    private boolean showSketches = true;
}
