package com.cryptex.encryption;

public final class CaesarCipher {
    private CaesarCipher() {
    }

    public static String encrypt(String text, int shift) {
        validateShift(shift);
        return transform(text, shift);
    }

    public static String decrypt(String text, int shift) {
        validateShift(shift);
        return transform(text, 26 - shift);
    }

    private static String transform(String text, int shift) {
        StringBuilder result = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character >= 'A' && character <= 'Z') {
                result.append((char) ('A' + (character - 'A' + shift) % 26));
            } else if (character >= 'a' && character <= 'z') {
                result.append((char) ('a' + (character - 'a' + shift) % 26));
            } else {
                result.append(character);
            }
        }
        return result.toString();
    }

    private static void validateShift(int shift) {
        if (shift < 0 || shift > 25) {
            throw new IllegalArgumentException("Caesar shift must be a whole number from 0 to 25.");
        }
    }
}