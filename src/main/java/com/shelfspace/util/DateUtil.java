package com.shelfspace.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class DateUtil {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    public static final DateTimeFormatter ISO_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    private DateUtil() {}

    public static String formatDate(LocalDate date) {
        if (date == null) return "—";
        return date.format(DATE_FMT);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "—";
        return dateTime.format(DATETIME_FMT);
    }

    public static LocalDate parseIsoDate(String dateStr) {
        if (!ValidationUtil.isNotBlank(dateStr)) return null;
        try {
            return LocalDate.parse(dateStr.trim(), ISO_DATE_FMT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Calculates overdue days between a due date and the effective return date (or today).
     * If within grace period, returns 0. If beyond grace period, returns the overdue days beyond due date.
     */
    public static long calculateOverdueDays(LocalDate dueDate, LocalDate actualReturnDate, int gracePeriodDays) {
        if (dueDate == null) return 0;
        LocalDate effectiveDate = (actualReturnDate != null) ? actualReturnDate : LocalDate.now();
        if (!effectiveDate.isAfter(dueDate)) {
            return 0;
        }
        long rawDays = ChronoUnit.DAYS.between(dueDate, effectiveDate);
        if (rawDays <= gracePeriodDays) {
            return 0; // Protected by grace period
        }
        // In academic library rules, once grace period is exceeded, fine is calculated on all overdue days
        return rawDays;
    }
}
