package com.cryptex.utilities;

import java.security.SecureRandom;

public final class KeyGeneratorUtil {
    private static final String UPPERCASE = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "!@#$%&*+-=?";
    private static final String ALL = UPPERCASE + LOWERCASE + DIGITS + SYMBOLS;
    private static final SecureRandom RANDOM = new SecureRandom();

    private KeyGeneratorUtil() {
    }

    public static char[] generatePassword(int length) {
        if (length < 16) {
            throw new IllegalArgumentException("Generated AES passwords must be at least 16 characters long.");
        }

        char[] password = new char[length];
        password[0] = pick(UPPERCASE);
        password[1] = pick(LOWERCASE);
        password[2] = pick(DIGITS);
        password[3] = pick(SYMBOLS);
        for (int index = 4; index < length; index++) {
            password[index] = pick(ALL);
        }
        for (int index = password.length - 1; index > 0; index--) {
            int swapIndex = RANDOM.nextInt(index + 1);
            char current = password[index];
            password[index] = password[swapIndex];
            password[swapIndex] = current;
        }
        return password;
    }

    private static char pick(String alphabet) {
        return alphabet.charAt(RANDOM.nextInt(alphabet.length()));
    }
}