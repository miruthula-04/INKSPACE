package com.shelfspace.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

public final class PasswordUtil {

    private static final int BCRYPT_COST = 12;

    private PasswordUtil() {}

    public static String hashPassword(String plaintext) {
        if (!ValidationUtil.isNotBlank(plaintext)) {
            throw new IllegalArgumentException("Password cannot be blank");
        }
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plaintext.toCharArray());
    }

    public static boolean checkPassword(String plaintext, String hashedPassword) {
        if (!ValidationUtil.isNotBlank(plaintext) || !ValidationUtil.isNotBlank(hashedPassword)) {
            return false;
        }
        try {
            BCrypt.Result result = BCrypt.verifyer().verify(plaintext.toCharArray(), hashedPassword.toCharArray());
            return result.verified;
        } catch (Exception e) {
            return false;
        }
    }
}
