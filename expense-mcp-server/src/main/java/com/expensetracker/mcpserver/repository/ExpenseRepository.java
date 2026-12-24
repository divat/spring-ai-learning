package com.expensetracker.mcpserver.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.expensetracker.mcpserver.model.Expense;

import jakarta.annotation.PostConstruct;

@Repository
public class ExpenseRepository {

    private final Map<Long, Expense> expenses = new HashMap<>();

    @PostConstruct
    public void loadSampleData() {

        expenses.put(1L, new Expense(
                1L, "Grocery shopping", "FOOD",
                new BigDecimal("1500.00"), "INR",
                LocalDate.of(2026, 12, 2), "UPI"));

        expenses.put(2L, new Expense(
                2L, "Restaurant", "FOOD",
                new BigDecimal("850.00"), "INR",
                LocalDate.of(2026, 12, 5), "UPI"));

        expenses.put(3L, new Expense(
                3L, "Flight ticket", "TRAVEL",
                new BigDecimal("6500.00"), "INR",
                LocalDate.of(2026, 12, 8), "UPI"));

        expenses.put(4L, new Expense(
                4L, "Supermarket", "FOOD",
                new BigDecimal("2200.00"), "INR",
                LocalDate.of(2026, 11, 15), "CASH"));

        expenses.put(5L, new Expense(
                5L, "Train ticket", "TRAVEL",
                new BigDecimal("1500.00"), "INR",
                LocalDate.of(2026, 12, 12), "CARD"));

        expenses.put(6L, new Expense(
                6L, "Electronics", "SHOPPING",
                new BigDecimal("4000.00"), "INR",
                LocalDate.of(2026, 12, 15), "UPI"));

        expenses.put(7L, new Expense(
                7L, "Restaurant", "FOOD",
                new BigDecimal("1950.00"), "INR",
                LocalDate.of(2026, 10, 20),  "CASH"));

    }

    public Map<Long, Expense> findAll() {
        return expenses;
    }

    public List<Expense> findByPaymentMethod(String paymentMethod) {
        return expenses.values().stream()
                .filter(expense -> expense.paymentMethod()
                        .equalsIgnoreCase(paymentMethod))
                .toList();
    }

}
