package com.shelfspace.util;

import java.time.Year;
import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[(]?[0-9]{1,4}[)]?[-\\s./0-9]{6,16}$"
    );

    private ValidationUtil() {}

    public static boolean isNotBlank(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (!isNotBlank(email)) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (!isNotBlank(phone)) return false;
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidYear(Integer year) {
        if (year == null) return false;
        int currentYear = Year.now().getValue();
        return year >= 1000 && year <= (currentYear + 2);
    }

    public static boolean isValidCopies(int total, int available) {
        return total > 0 && available >= 0 && available <= total;
    }

    /**
     * Validates ISBN-10 or ISBN-13 checksum.
     */
    public static boolean isValidIsbn(String rawIsbn) {
        if (!isNotBlank(rawIsbn)) return false;
        String cleaned = rawIsbn.replaceAll("[-\\s]", "").trim().toUpperCase();

        if (cleaned.length() == 10) {
            return isValidIsbn10(cleaned);
        } else if (cleaned.length() == 13) {
            return isValidIsbn13(cleaned);
        }
        return false;
    }

    private static boolean isValidIsbn10(String isbn10) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            char c = isbn10.charAt(i);
            if (!Character.isDigit(c)) return false;
            sum += (c - '0') * (10 - i);
        }
        char checkChar = isbn10.charAt(9);
        int checkVal;
        if (checkChar == 'X') {
            checkVal = 10;
        } else if (Character.isDigit(checkChar)) {
            checkVal = checkChar - '0';
        } else {
            return false;
        }
        sum += checkVal;
        return (sum % 11) == 0;
    }

    private static boolean isValidIsbn13(String isbn13) {
        if (!isbn13.startsWith("978") && !isbn13.startsWith("979")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            char c = isbn13.charAt(i);
            if (!Character.isDigit(c)) return false;
            int digit = c - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        char checkChar = isbn13.charAt(12);
        if (!Character.isDigit(checkChar)) return false;
        int checkDigit = checkChar - '0';

        int remainder = sum % 10;
        int expected = (remainder == 0) ? 0 : 10 - remainder;
        return checkDigit == expected;
    }
}
