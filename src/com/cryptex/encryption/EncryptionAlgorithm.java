package com.cryptex.encryption;

public enum EncryptionAlgorithm {
    AES("AES-256 (GCM)"),
    CAESAR("Caesar Cipher"),
    VIGENERE("Vigenere Cipher");

    private final String displayName;

    EncryptionAlgorithm(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}