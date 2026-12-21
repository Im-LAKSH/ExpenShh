package com.example.expenseapi.repository;

import com.example.expenseapi.entity.RecurringBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecurringBillRepository extends JpaRepository<RecurringBill, Long> {
    List<RecurringBill> findByUserIdOrderByDueDayAscIdAsc(Long userId);
    Optional<RecurringBill> findByIdAndUserId(Long id, Long userId);
    void deleteByUserId(Long userId);
}
