package com.cryptex;

import com.cryptex.encryption.AESEncryption;
import com.cryptex.encryption.CaesarCipher;
import com.cryptex.encryption.CryptoService;
import com.cryptex.encryption.EncryptionAlgorithm;
import com.cryptex.encryption.VigenereCipher;
import com.cryptex.utilities.FileHandler;
import com.cryptex.utilities.KeyGeneratorUtil;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AllTests {
    private static int passed;

    private AllTests() {
    }

    public static void main(String[] args) throws Exception {
        run("AES round trip", AllTests::aesRoundTrip);
        run("AES wrong password", AllTests::aesWrongPassword);
        run("AES corrupted ciphertext", AllTests::aesCorruptedCiphertext);
        run("AES randomized output", AllTests::aesRandomizedOutput);
        run("Caesar round trip and case", AllTests::caesarRoundTrip);
        run("Vigenere round trip", AllTests::vigenereRoundTrip);
        run("Empty input validation", AllTests::emptyInputValidation);
        run("Invalid key validation", AllTests::invalidKeyValidation);
        run("Special characters and spaces", AllTests::specialCharacters);
        run("Unicode text", AllTests::unicodeText);
        run("Secure password generation", AllTests::securePasswordGeneration);
        run("UTF-8 file handling", AllTests::fileHandling);
        System.out.println("Passed " + passed + " tests.");
    }

    private static void aesRoundTrip() throws Exception {
        String text = "Confidential notes 123!";
        String encrypted = AESEncryption.encrypt(text, "correct horse".toCharArray());
        check(text.equals(AESEncryption.decrypt(encrypted, "correct horse".toCharArray())), "AES round trip mismatch");
    }

    private static void aesWrongPassword() throws Exception {
        String encrypted = AESEncryption.encrypt("secret", "first password".toCharArray());
        expectSecurityFailure(() -> AESEncryption.decrypt(encrypted, "wrong password".toCharArray()));
    }

    private static void aesCorruptedCiphertext() throws Exception {
        String encrypted = AESEncryption.encrypt("secret", "password".toCharArray());
        String prefix = "CRYPTEX:AESGCM:v1:";
        byte[] payload = Base64.getDecoder().decode(encrypted.substring(prefix.length()));
        payload[payload.length - 1] ^= 0x01;
        String corrupted = prefix + Base64.getEncoder().encodeToString(payload);
        expectSecurityFailure(() -> AESEncryption.decrypt(corrupted, "password".toCharArray()));
    }

    private static void aesRandomizedOutput() throws Exception {
        String first = AESEncryption.encrypt("same message", "password".toCharArray());
        String second = AESEncryption.encrypt("same message", "password".toCharArray());
        check(!first.equals(second), "Repeated AES encryption unexpectedly produced identical output");
    }

    private static void caesarRoundTrip() {
        String text = "Hello, World! 123";
        check(text.equals(CaesarCipher.decrypt(CaesarCipher.encrypt(text, 3), 3)), "Caesar round trip mismatch");
    }

    private static void vigenereRoundTrip() {
        String text = "Attack at Dawn!";
        check(text.equals(VigenereCipher.decrypt(VigenereCipher.encrypt(text, "LEMON"), "LEMON")),
                "Vigenere round trip mismatch");
    }

    private static void emptyInputValidation() throws Exception {
        expectIllegalArgument(() -> CryptoService.process(EncryptionAlgorithm.AES, true, "", "password".toCharArray()));
    }

    private static void invalidKeyValidation() {
        expectIllegalArgument(() -> VigenereCipher.encrypt("text", "key 2"));
        expectIllegalArgument(() -> CaesarCipher.encrypt("text", 26));
    }

    private static void specialCharacters() {
        String text = "  Hello, world!\nTabs\tand 42. ";
        check(text.equals(CaesarCipher.decrypt(CaesarCipher.encrypt(text, 19), 19)), "Caesar changed spacing or punctuation");
        check(text.equals(VigenereCipher.decrypt(VigenereCipher.encrypt(text, "Secret"), "Secret")),
                "Vigenere changed spacing or punctuation");
    }

    private static void unicodeText() throws Exception {
        String text = "Zażółć gęślą jaźń — 東京 🌿";
        String encrypted = AESEncryption.encrypt(text, "unicode password".toCharArray());
        check(text.equals(AESEncryption.decrypt(encrypted, "unicode password".toCharArray())), "AES Unicode round trip mismatch");
        check(text.equals(CaesarCipher.decrypt(CaesarCipher.encrypt(text, 4), 4)), "Caesar Unicode round trip mismatch");
    }

    private static void securePasswordGeneration() {
        char[] password = KeyGeneratorUtil.generatePassword(24);
        try {
            String value = new String(password);
            boolean hasSymbol = false;
            for (char character : password) {
                if (!Character.isLetterOrDigit(character)) {
                    hasSymbol = true;
                    break;
                }
            }
            check(value.length() == 24, "Generated password has an unexpected length");
            check(value.matches(".*[A-Z].*") && value.matches(".*[a-z].*")
                    && value.matches(".*[0-9].*") && hasSymbol,
                    "Generated password is missing a character category");
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    private static void fileHandling() throws Exception {
        Path directory = Files.createTempDirectory("cryptex-tests-");
        Path file = directory.resolve("round-trip.txt");
        String text = "UTF-8 text: café, 東京, 🌿\nsecond line";
        try {
            FileHandler.writeText(file, text);
            check(text.equals(FileHandler.readText(file)), "UTF-8 file round trip mismatch");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    private static void expectSecurityFailure(ThrowingRunnable action) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected a security failure");
        } catch (GeneralSecurityException expected) {
            check(true, "");
        }
    }

    private static void expectIllegalArgument(ThrowingRunnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid input to be rejected");
        } catch (IllegalArgumentException expected) {
            check(true, "");
        } catch (Exception exception) {
            throw new AssertionError("Unexpected exception", exception);
        }
    }

    private static void run(String name, ThrowingRunnable test) throws Exception {
        test.run();
        passed++;
        System.out.println("PASS " + name);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}