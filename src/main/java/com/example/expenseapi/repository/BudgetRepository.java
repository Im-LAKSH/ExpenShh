package com.example.expenseapi.repository;

import com.example.expenseapi.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserId(Long userId);

    Optional<Budget> findByUserIdAndYearAndMonth(Long userId, Integer year, Integer month);

    boolean existsByUserIdAndYearAndMonth(Long userId, Integer year, Integer month);

    void deleteByUserId(Long userId);
}
