package com.example.expenseapi.controller;

import com.example.expenseapi.dto.RecurringBillRequest;
import com.example.expenseapi.dto.RecurringBillResponse;
import com.example.expenseapi.service.RecurringBillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-bills")
public class RecurringBillController {

    private final RecurringBillService recurringBillService;

    public RecurringBillController(RecurringBillService recurringBillService) {
        this.recurringBillService = recurringBillService;
    }

    @GetMapping
    public List<RecurringBillResponse> list() {
        return recurringBillService.listBills();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecurringBillResponse create(@Valid @RequestBody RecurringBillRequest request) {
        return recurringBillService.createBill(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        recurringBillService.deleteBill(id);
    }
}
