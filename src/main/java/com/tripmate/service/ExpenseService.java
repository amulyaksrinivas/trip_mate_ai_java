package com.tripmate.service;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Expense;
import com.tripmate.entity.Trip;
import com.tripmate.repository.ExpenseRepository;
import com.tripmate.repository.TripRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ExpenseService {
    private final ExpenseRepository expenses;
    private final TripRepository trips;

    public ExpenseService(ExpenseRepository expenses, TripRepository trips) {
        this.expenses = expenses;
        this.trips = trips;
    }

    public List<Map<String, Object>> list(AppUser user, Long tripId) {
        List<Expense> rows = tripId == null
                ? expenses.findAllByUserOrderByCreatedAtDesc(user)
                : expenses.findByTripIdOrderByCreatedAtDesc(tripId);
        return rows.stream()
                .filter(row -> tripId == null || row.getUser().getId().equals(user.getId()))
                .map(this::summary).toList();
    }

    @Transactional
    public Map<String, Object> create(AppUser user, ExpenseRequest request) {
        Trip trip = null;
        if (request.tripId() != null) {
            trip = trips.findByIdAndOwner(request.tripId(), user)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found."));
        }
        validate(request);
        Expense expense = expenses.save(new Expense(trip, user, request.category().trim(),
                request.description(), request.amount(),
                normalizeType(request.expenseType()), request.expenseDate()));
        return summary(expense);
    }

    @Transactional
    public Map<String, Object> update(AppUser user, long id, ExpenseRequest request) {
        Expense expense = findOwned(user, id);
        validate(request);
        expense.update(request.category().trim(), request.description(), request.amount(),
                normalizeType(request.expenseType()), request.expenseDate());
        return summary(expenses.save(expense));
    }

    @Transactional
    public void delete(AppUser user, long id) {
        expenses.delete(findOwned(user, id));
    }

    private Expense findOwned(AppUser user, long id) {
        Expense expense = expenses.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found."));
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found.");
        }
        return expense;
    }

    private void validate(ExpenseRequest request) {
        if (request.category() == null || request.category().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expense category is required.");
        }
        if (request.amount() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expense amount cannot be negative.");
        }
    }

    private String normalizeType(String type) {
        String value = type == null ? "ACTUAL" : type.trim().toUpperCase(Locale.ROOT);
        return value.equals("ESTIMATED") ? "ESTIMATED" : "ACTUAL";
    }

    private Map<String, Object> summary(Expense expense) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", expense.getId());
        row.put("tripId", expense.getTrip() == null ? null : expense.getTrip().getId());
        row.put("category", expense.getCategory());
        row.put("description", expense.getDescription());
        row.put("amount", expense.getAmount());
        row.put("expenseType", expense.getExpenseType());
        row.put("expenseDate", expense.getExpenseDate());
        row.put("createdAt", expense.getCreatedAt());
        return row;
    }

    public Map<String, Object> summaryForUser(AppUser user, Long tripId, Double budgetOverride) {
        List<Expense> rows = tripId == null
                ? expenses.findAllByUserOrderByCreatedAtDesc(user)
                : expenses.findByTripIdOrderByCreatedAtDesc(tripId).stream()
                        .filter(row -> row.getUser().getId().equals(user.getId())).toList();
        Map<String, Double> estimated = new LinkedHashMap<>();
        Map<String, Double> actual = new LinkedHashMap<>();
        double estimatedTotal = 0;
        double actualTotal = 0;
        for (Expense row : rows) {
            if ("ESTIMATED".equals(row.getExpenseType())) {
                estimated.merge(row.getCategory(), row.getAmount(), Double::sum);
                estimatedTotal += row.getAmount();
            } else {
                actual.merge(row.getCategory(), row.getAmount(), Double::sum);
                actualTotal += row.getAmount();
            }
        }
        double budget = budgetOverride != null ? budgetOverride : 0;
        if (budget <= 0 && tripId != null) {
            Trip trip = trips.findById(tripId).orElse(null);
            if (trip != null) budget = trip.getBudget();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("estimatedByCategory", estimated);
        result.put("actualByCategory", actual);
        result.put("estimatedTotal", Math.round(estimatedTotal));
        result.put("actualTotal", Math.round(actualTotal));
        result.put("difference", Math.round(actualTotal - estimatedTotal));
        result.put("budget", Math.round(budget));
        result.put("remaining", Math.round(budget - actualTotal));
        result.put("overBudget", budget > 0 && actualTotal > budget);
        result.put("categories", new ArrayList<>(estimated.keySet()));
        return result;
    }

    public record ExpenseRequest(Long tripId, String category, String description, double amount,
            String expenseType, LocalDate expenseDate) { }
}
