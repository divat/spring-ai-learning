package com.dhivakar.ai.integration.expense.dto;


import java.util.ArrayList;
import java.util.List;

import com.dhivakar.ai.integration.expense.dto.ExpenseRecord;

public class ExpenseContextTestData {

    public static List<ExpenseRecord> generate(
            List<ExpenseRecord> originalExpenses) {

        List<ExpenseRecord> testExpenses = new ArrayList<>();

        for (int i = 0; i < 500; i++) {
            ExpenseRecord original =
                    originalExpenses.get(i % originalExpenses.size());

            testExpenses.add(original);
        }

        return testExpenses;
    }
}
