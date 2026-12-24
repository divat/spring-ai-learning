
package com.dhivakar.ai.service.capability.expense;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Map;

@Component
public class ExpenseQueryDateResolver {

    private static final Map<String, Month> MONTH_ALIASES = Map.ofEntries(
            Map.entry("JAN", Month.JANUARY),
            Map.entry("FEB", Month.FEBRUARY),
            Map.entry("MAR", Month.MARCH),
            Map.entry("APR", Month.APRIL),
            Map.entry("MAY", Month.MAY),
            Map.entry("JUN", Month.JUNE),
            Map.entry("JUL", Month.JULY),
            Map.entry("AUG", Month.AUGUST),
            Map.entry("SEP", Month.SEPTEMBER),
            Map.entry("SEPT", Month.SEPTEMBER),
            Map.entry("OCT", Month.OCTOBER),
            Map.entry("NOV", Month.NOVEMBER),
            Map.entry("DEC", Month.DECEMBER)
    );

    public DateRange resolve(String month, String year) {

        if (month == null || month.isBlank()
                || year == null || year.isBlank()) {
            throw new IllegalArgumentException(
                    "Month and year are required for expense queries"
            );
        }

        Month parsedMonth = resolveMonth(month);

        int parsedYear;

        try {
            parsedYear = Integer.parseInt(year.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid year: " + year,
                    exception
            );
        }

        YearMonth yearMonth = YearMonth.of(parsedYear, parsedMonth);

        return new DateRange(
                yearMonth.atDay(1),
                yearMonth.atEndOfMonth()
        );
    }

    private Month resolveMonth(String month) {

        String normalizedMonth = month.trim()
                .toUpperCase(Locale.ROOT);

        // Supports full names: DECEMBER, JANUARY, etc.
        try {
            return Month.valueOf(normalizedMonth);
        } catch (IllegalArgumentException ignored) {
            // Continue with abbreviated month lookup.
        }

        // Supports abbreviations: DEC, JAN, SEPT, etc.
        Month resolvedMonth = MONTH_ALIASES.get(normalizedMonth);

        if (resolvedMonth == null) {
            throw new IllegalArgumentException(
                    "Unsupported month value: " + month
            );
        }

        return resolvedMonth;
    }

    public record DateRange(
            LocalDate fromDate,
            LocalDate toDate
    ) {
    }
}
