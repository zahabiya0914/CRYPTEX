package com.cryptex.encryption;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class AESEncryption {
    private static final String PREFIX = "CRYPTEX:AESGCM:v1:";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String KDF = "PBKDF2WithHmacSHA256";
    private static final int SALT_LENGTH = 16;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private AESEncryption() {
    }

    public static String encrypt(String plaintext, char[] password) throws GeneralSecurityException {
        byte[] salt = new byte[SALT_LENGTH];
        byte[] iv = new byte[IV_LENGTH];
        RANDOM.nextBytes(salt);
        RANDOM.nextBytes(iv);

        byte[] plaintextBytes = plaintext.getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext;
        try {
            byte[] key = deriveKey(password, salt);
            try {
                Cipher cipher = Cipher.getInstance(TRANSFORMATION);
                cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"),
                        new GCMParameterSpec(TAG_LENGTH_BITS, iv));
                ciphertext = cipher.doFinal(plaintextBytes);
            } finally {
                Arrays.fill(key, (byte) 0);
            }
        } finally {
            Arrays.fill(plaintextBytes, (byte) 0);
        }

        ByteBuffer payload = ByteBuffer.allocate(salt.length + iv.length + ciphertext.length);
        payload.put(salt).put(iv).put(ciphertext);
        return PREFIX + Base64.getEncoder().encodeToString(payload.array());
    }

    public static String decrypt(String encrypted, char[] password) throws GeneralSecurityException {
        if (encrypted == null || !encrypted.startsWith(PREFIX)) {
            throw new GeneralSecurityException("This is not a supported CRYPTEX AES-GCM v1 value.");
        }

        byte[] payload;
        try {
            payload = Base64.getDecoder().decode(encrypted.substring(PREFIX.length()));
        } catch (IllegalArgumentException exception) {
            throw new GeneralSecurityException("The encrypted value is not valid Base64 data.");
        }

        int minimumLength = SALT_LENGTH + IV_LENGTH + (TAG_LENGTH_BITS / 8);
        if (payload.length < minimumLength) {
            throw new GeneralSecurityException("The encrypted value is incomplete or corrupted.");
        }

        ByteBuffer buffer = ByteBuffer.wrap(payload);
        byte[] salt = new byte[SALT_LENGTH];
        byte[] iv = new byte[IV_LENGTH];
        byte[] ciphertext = new byte[buffer.remaining() - SALT_LENGTH - IV_LENGTH];
        buffer.get(salt).get(iv).get(ciphertext);

        byte[] key = deriveKey(password, salt);
        byte[] plaintext = null;
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (AEADBadTagException exception) {
            throw new GeneralSecurityException(
                    "Decryption failed: the password is incorrect or the data has been modified.");
        } finally {
            Arrays.fill(key, (byte) 0);
            if (plaintext != null) {
                Arrays.fill(plaintext, (byte) 0);
            }
        }
    }

    private static byte[] deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(KDF).generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}