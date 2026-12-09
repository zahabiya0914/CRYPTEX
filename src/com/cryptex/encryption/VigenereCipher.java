package com.cryptex.encryption;

public final class VigenereCipher {
    private VigenereCipher() {
    }

    public static String encrypt(String text, String key) {
        validateKey(key);
        return transform(text, key, 1);
    }

    public static String decrypt(String text, String key) {
        validateKey(key);
        return transform(text, key, -1);
    }

    public static void validateKey(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Enter an alphabetic Vigenere key.");
        }
        for (int index = 0; index < key.length(); index++) {
            char character = key.charAt(index);
            if (!((character >= 'A' && character <= 'Z') || (character >= 'a' && character <= 'z'))) {
                throw new IllegalArgumentException("Vigenere keys can contain English letters only (A-Z).");
            }
        }
    }

    private static String transform(String text, String key, int direction) {
        StringBuilder result = new StringBuilder(text.length());
        int keyIndex = 0;
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character >= 'A' && character <= 'Z') {
                int shift = Character.toLowerCase(key.charAt(keyIndex++ % key.length())) - 'a';
                result.append((char) ('A' + Math.floorMod(character - 'A' + direction * shift, 26)));
            } else if (character >= 'a' && character <= 'z') {
                int shift = Character.toLowerCase(key.charAt(keyIndex++ % key.length())) - 'a';
                result.append((char) ('a' + Math.floorMod(character - 'a' + direction * shift, 26)));
            } else {
                result.append(character);
            }
        }
        return result.toString();
    }
}