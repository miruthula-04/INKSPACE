package com.shelfspace.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordUtilTest {

    @Test
    @DisplayName("Should hash passwords with BCrypt and verify correctly")
    void shouldHashAndVerifyPassword() {
        String rawPassword = "CorrectHorseBatteryStaple!";
        String hash = PasswordUtil.hashPassword(rawPassword);

        assertThat(hash).isNotNull().startsWith("$2a$12$");
        assertThat(PasswordUtil.checkPassword(rawPassword, hash)).isTrue();
        assertThat(PasswordUtil.checkPassword("WrongPassword123", hash)).isFalse();
    }

    @Test
    @DisplayName("Should throw when attempting to hash blank password")
    void shouldRejectBlankPassword() {
        assertThatThrownBy(() -> PasswordUtil.hashPassword(""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
