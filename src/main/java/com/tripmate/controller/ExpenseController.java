package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.service.ExpenseService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenses;

    public ExpenseController(ExpenseService expenses) {
        this.expenses = expenses;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) Long tripId, Authentication authentication) {
        return expenses.list((AppUser) authentication.getPrincipal(), tripId);
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody ExpenseService.ExpenseRequest request, Authentication authentication) {
        return expenses.create((AppUser) authentication.getPrincipal(), request);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody ExpenseService.ExpenseRequest request,
            Authentication authentication) {
        return expenses.update((AppUser) authentication.getPrincipal(), id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable long id, Authentication authentication) {
        expenses.delete((AppUser) authentication.getPrincipal(), id);
        return Map.of("message", "Expense deleted.");
    }

    @GetMapping("/summary")
    public Map<String, Object> summary(@RequestParam(required = false) Long tripId,
            @RequestParam(required = false) Double budget, Authentication authentication) {
        return expenses.summaryForUser((AppUser) authentication.getPrincipal(), tripId, budget);
    }
}
