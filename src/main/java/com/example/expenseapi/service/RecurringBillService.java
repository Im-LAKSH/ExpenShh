package com.example.expenseapi.service;

import com.example.expenseapi.dto.RecurringBillRequest;
import com.example.expenseapi.dto.RecurringBillResponse;
import com.example.expenseapi.entity.RecurringBill;
import com.example.expenseapi.entity.User;
import com.example.expenseapi.exception.ResourceNotFoundException;
import com.example.expenseapi.repository.RecurringBillRepository;
import com.example.expenseapi.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RecurringBillService {

    private final RecurringBillRepository recurringBillRepository;
    private final CurrentUser currentUser;

    public RecurringBillService(RecurringBillRepository recurringBillRepository, CurrentUser currentUser) {
        this.recurringBillRepository = recurringBillRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<RecurringBillResponse> listBills() {
        Long userId = currentUser.requireUserId();
        return recurringBillRepository.findByUserIdOrderByDueDayAscIdAsc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public RecurringBillResponse createBill(RecurringBillRequest request) {
        User user = currentUser.requireUserEntity();
        RecurringBill bill = RecurringBill.builder()
                .user(user)
                .name(request.getName().trim())
                .amount(request.getAmount())
                .category(request.getCategory())
                .dueDay(request.getDueDay())
                .build();
        return toResponse(recurringBillRepository.save(bill));
    }

    public void deleteBill(Long id) {
        Long userId = currentUser.requireUserId();
        RecurringBill bill = recurringBillRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurring bill not found with id: " + id));
        recurringBillRepository.delete(bill);
    }

    private RecurringBillResponse toResponse(RecurringBill bill) {
        return RecurringBillResponse.builder()
                .id(bill.getId())
                .name(bill.getName())
                .amount(bill.getAmount())
                .category(bill.getCategory())
                .dueDay(bill.getDueDay())
                .createdAt(bill.getCreatedAt())
                .build();
    }
}
