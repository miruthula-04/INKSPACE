package com.shelfspace.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationUtilTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "9780132350884", // Clean Code (ISBN-13)
            "978-0-13-235088-4", // Hyphenated ISBN-13
            "9780201633610", // Design Patterns
            "0132350882", // Clean Code (ISBN-10)
            "0-201-63361-2", // Design Patterns (ISBN-10)
            "080442957X" // Valid ISBN-10 ending with 'X'
    })
    @DisplayName("Should accept valid ISBN-10 and ISBN-13 numbers")
    void shouldAcceptValidIsbns(String isbn) {
        assertThat(ValidationUtil.isValidIsbn(isbn)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "9780132350885", // Bad checksum ISBN-13
            "0132350883", // Bad checksum ISBN-10
            "12345", // Too short
            "not-an-isbn",
            "",
            "   "
    })
    @DisplayName("Should reject invalid or corrupt ISBN numbers")
    void shouldRejectInvalidIsbns(String isbn) {
        assertThat(ValidationUtil.isValidIsbn(isbn)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "user@oakridge.edu",
            "first.last@college.org",
            "student_123@sub.domain.co"
    })
    @DisplayName("Should validate valid email addresses")
    void shouldValidateEmails(String email) {
        assertThat(ValidationUtil.isValidEmail(email)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "plainaddress",
            "@missinguser.com",
            "user@",
            "",
            "   "
    })
    @DisplayName("Should reject malformed emails")
    void shouldRejectMalformedEmails(String email) {
        assertThat(ValidationUtil.isValidEmail(email)).isFalse();
    }

    @Test
    @DisplayName("Should validate publication year boundaries")
    void shouldValidatePublicationYear() {
        assertThat(ValidationUtil.isValidYear(2022)).isTrue();
        assertThat(ValidationUtil.isValidYear(1994)).isTrue();
        assertThat(ValidationUtil.isValidYear(999)).isFalse(); // too early
        assertThat(ValidationUtil.isValidYear(3000)).isFalse(); // far future
        assertThat(ValidationUtil.isValidYear(null)).isFalse();
    }

    @Test
    @DisplayName("Should validate total vs available copy counts")
    void shouldValidateCopyCounts() {
        assertThat(ValidationUtil.isValidCopies(5, 5)).isTrue();
        assertThat(ValidationUtil.isValidCopies(5, 0)).isTrue();
        assertThat(ValidationUtil.isValidCopies(5, 6)).isFalse(); // available > total
        assertThat(ValidationUtil.isValidCopies(0, 0)).isFalse(); // zero total
        assertThat(ValidationUtil.isValidCopies(5, -1)).isFalse(); // negative available
    }
}
