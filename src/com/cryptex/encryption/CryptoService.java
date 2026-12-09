package com.cryptex.encryption;

import java.security.GeneralSecurityException;

public final class CryptoService {
    private CryptoService() {
    }

    public static String process(EncryptionAlgorithm algorithm, boolean encrypt, String text, char[] key)
            throws GeneralSecurityException {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Enter some text before continuing.");
        }
        if (algorithm == null) {
            throw new IllegalArgumentException("Select an encryption algorithm.");
        }
        if (key == null || key.length == 0) {
            throw new IllegalArgumentException("Enter a key or password before continuing.");
        }

        return switch (algorithm) {
            case AES -> encrypt ? AESEncryption.encrypt(text, key) : AESEncryption.decrypt(text, key);
            case CAESAR -> processCaesar(text, key, encrypt);
            case VIGENERE -> processVigenere(text, key, encrypt);
        };
    }

    private static String processCaesar(String text, char[] key, boolean encrypt) {
        String value = new String(key).trim();
        int shift;
        try {
            shift = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a whole-number Caesar shift from 0 to 25.");
        }
        if (shift < 0 || shift > 25) {
            throw new IllegalArgumentException("Caesar shift must be a whole number from 0 to 25.");
        }
        return encrypt ? CaesarCipher.encrypt(text, shift) : CaesarCipher.decrypt(text, shift);
    }

    private static String processVigenere(String text, char[] key, boolean encrypt) {
        String value = new String(key);
        VigenereCipher.validateKey(value);
        return encrypt ? VigenereCipher.encrypt(text, value) : VigenereCipher.decrypt(text, value);
    }
}