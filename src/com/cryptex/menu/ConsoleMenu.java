package com.cryptex.menu;

import com.cryptex.encryption.CryptoService;
import com.cryptex.encryption.EncryptionAlgorithm;
import com.cryptex.utilities.FileHandler;
import com.cryptex.utilities.KeyGeneratorUtil;
import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Arrays;

public final class ConsoleMenu {
    private final BufferedReader input;
    private final PrintStream output;
    private final Console console;

    public ConsoleMenu() {
        this(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out, System.console());
    }

    ConsoleMenu(BufferedReader input, PrintStream output, Console console) {
        this.input = input;
        this.output = output;
        this.console = console;
    }

    public void run() throws IOException {
        while (true) {
            output.println();
            output.println("CRYPTEX - Text Encryption & Decryption System");
            output.println("1. Encrypt Text");
            output.println("2. Decrypt Text");
            output.println("3. Generate Secure Password");
            output.println("4. Algorithm Information");
            output.println("5. Exit");
            String choice = readLine("Enter your choice: ");
            if (choice == null) {
                output.println("\nInput closed. Exiting CRYPTEX.");
                return;
            }

            switch (choice.trim()) {
                case "1" -> processText(true);
                case "2" -> processText(false);
                case "3" -> generatePassword();
                case "4" -> showAlgorithmInformation();
                case "5" -> {
                    output.println("Goodbye.");
                    return;
                }
                default -> output.println("Invalid selection. Enter a number from 1 to 5.");
            }
        }
    }

    private void processText(boolean encrypt) throws IOException {
        EncryptionAlgorithm algorithm = chooseAlgorithm(encrypt);
        if (algorithm == null) {
            return;
        }

        String text = chooseTextInput();
        if (text == null) {
            return;
        }
        if (text.isEmpty()) {
            output.println("Error: input text cannot be empty.");
            return;
        }

        String enteredKey = readLine("Enter " + (algorithm == EncryptionAlgorithm.AES ? "password" : "key") + ": ");
        if (enteredKey == null) {
            output.println("\nInput closed. Returning to the main menu.");
            return;
        }
        char[] key = enteredKey.toCharArray();
        try {
            String result = CryptoService.process(algorithm, encrypt, text, key);
            output.println();
            output.println(encrypt ? "Encryption successful:" : "Decryption successful:");
            output.println("----------------------------------------");
            output.println(result);
            output.println("----------------------------------------");
            saveResult(result);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            output.println("Error: " + exception.getMessage());
        } finally {
            Arrays.fill(key, '\0');
        }
    }

    private EncryptionAlgorithm chooseAlgorithm(boolean encrypt) throws IOException {
        while (true) {
            output.println();
            output.println(encrypt ? "Encryption Menu" : "Decryption Menu");
            output.println("1. AES-256 (GCM)");
            output.println("2. Caesar Cipher");
            output.println("3. Vigenere Cipher");
            output.println("4. Back to Main Menu");
            String choice = readLine("Choose an algorithm: ");
            if (choice == null || choice.trim().equals("4")) {
                return null;
            }
            switch (choice.trim()) {
                case "1":
                    return EncryptionAlgorithm.AES;
                case "2":
                    return EncryptionAlgorithm.CAESAR;
                case "3":
                    return EncryptionAlgorithm.VIGENERE;
                default:
                    output.println("Invalid selection. Enter a number from 1 to 4.");
            }
        }
    }

    private String chooseTextInput() throws IOException {
        while (true) {
            output.println();
            output.println("Text Input");
            output.println("1. Enter text in the console");
            output.println("2. Load text from a file");
            output.println("3. Back to Main Menu");
            String choice = readLine("Choose an input method: ");
            if (choice == null || choice.trim().equals("3")) {
                return null;
            }
            switch (choice.trim()) {
                case "1": {
                    String text = readLine("Enter text (one line): ");
                    return text == null ? null : text;
                }
                case "2": {
                    String fileName = readLine("Enter input file path: ");
                    if (fileName == null) {
                        return null;
                    }
                    try {
                        return FileHandler.readText(Path.of(fileName));
                    } catch (IOException | InvalidPathException exception) {
                        output.println("Error reading file: " + exception.getMessage());
                        return null;
                    }
                }
                default:
                    output.println("Invalid selection. Enter a number from 1 to 3.");
            }
        }
    }

    private void saveResult(String result) throws IOException {
        while (true) {
            String answer = readLine("Save this result to a text file? (y/n): ");
            if (answer == null || answer.trim().equalsIgnoreCase("n")) {
                return;
            }
            if (answer.trim().equalsIgnoreCase("y")) {
                String fileName = readLine("Enter output file path: ");
                if (fileName == null) {
                    return;
                }
                try {
                    FileHandler.writeText(Path.of(fileName), result);
                    output.println("Result saved to " + fileName);
                } catch (IOException | InvalidPathException exception) {
                    output.println("Error saving file: " + exception.getMessage());
                }
                return;
            }
            output.println("Enter y or n.");
        }
    }

    private void generatePassword() throws IOException {
        String value = readLine("Password length (16-128, default 24): ");
        if (value == null) {
            return;
        }
        int length = 24;
        if (!value.isBlank()) {
            try {
                length = Integer.parseInt(value.trim());
            } catch (NumberFormatException exception) {
                output.println("Error: enter a whole-number password length from 16 to 128.");
                return;
            }
        }
        if (length < 16 || length > 128) {
            output.println("Error: password length must be from 16 to 128.");
            return;
        }

        char[] password = KeyGeneratorUtil.generatePassword(length);
        try {
            output.println("Generated secure password: " + new String(password));
            output.println("Store it safely; CRYPTEX does not save or recover generated passwords.");
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void showAlgorithmInformation() {
        output.println();
        output.println("Algorithm Information");
        output.println("AES-256-GCM: authenticated encryption using a random 16-byte salt,");
        output.println("a random 12-byte IV, and PBKDF2WithHmacSHA256 (210,000 iterations).");
        output.println("Output format: CRYPTEX:AESGCM:v1:<Base64(salt || IV || ciphertext || tag)>");
        output.println("Incorrect passwords and modified AES data fail authentication.");
        output.println("Caesar: rotates English letters by a shift from 0 to 25; educational only.");
        output.println("Vigenere: shifts English letters using an A-Z key; educational only.");
        output.println("Both classical ciphers preserve case and leave non-English letters,");
        output.println("spaces, digits, punctuation, and other Unicode characters unchanged.");
    }

    private String readLine(String prompt) throws IOException {
        output.print(prompt);
        output.flush();
        if (console != null) {
            if (prompt.startsWith("Enter password: ")) {
                char[] password = console.readPassword();
                if (password == null) {
                    return null;
                }
                try {
                    return new String(password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }
            return console.readLine();
        }
        return input.readLine();
    }
}
