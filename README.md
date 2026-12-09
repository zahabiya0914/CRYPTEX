# CRYPTEX – Text Encryption & Decryption System

CRYPTEX is a pure terminal-based Java application for encrypting and decrypting text. It uses only Java 21 and the standard library; it has no graphical interface, database, or external dependencies.

> AES-256-GCM is suitable for authenticated encryption when used with a strong password. Caesar and Vigenere are classical educational ciphers and must not be used to protect sensitive information.

## Requirements

- JDK 21 (both `java` and `javac` available on `PATH`)
- Windows for the supplied `run.bat`; the Java sources can also be compiled on other platforms

## Installation, Compilation, and Execution

Open Command Prompt in the project directory and run:

```bat
run.bat
```

The script compiles the application and its tests into `out\`, then starts the interactive terminal menu. To compile and run the test suite:

```bat
run.bat test
```

To compile and launch manually:

```bat
if not exist out mkdir out
javac --release 21 -encoding UTF-8 -d out -sourcepath src src\com\cryptex\Main.java tests\com\cryptex\AllTests.java
java -cp out com.cryptex.Main
```

## Main Menu

```text
1. Encrypt Text
2. Decrypt Text
3. Generate Secure Password
4. Algorithm Information
5. Exit
```

Encryption and decryption each offer AES-256 (GCM), Caesar, and Vigenere. Text can be entered as a console line or loaded from a UTF-8 text file. Results are printed in the terminal and can optionally be saved to a text file. Invalid selections, invalid keys, empty text, and file errors produce clear messages. The menu continues until Exit is selected or terminal input closes.

## Features and Algorithms

### AES-256-GCM

- Generates a fresh 16-byte salt and 12-byte IV with `SecureRandom` for every encryption.
- Derives a 256-bit AES key from the provided password with `PBKDF2WithHmacSHA256` and 210,000 iterations.
- Uses AES/GCM/NoPadding with a 128-bit authentication tag.
- Encodes output as `CRYPTEX:AESGCM:v1:<Base64(salt || IV || ciphertext || tag)>`.
- Rejects unsupported versions, malformed or truncated data, incorrect passwords, and modified ciphertext.
- Passwords and derived key bytes are not stored. When attached to a terminal, password entry uses the terminal's hidden-input facility; redirected input may be echoed by the terminal.

### Caesar Cipher

Accepts a shift from 0 to 25. English uppercase and lowercase letters are rotated while case is preserved; spaces, digits, punctuation, and other Unicode characters are unchanged.

### Vigenere Cipher

Accepts a non-empty key containing English letters A-Z only. Letter case is preserved, and all non-English letters, spaces, digits, punctuation, and other Unicode characters remain unchanged.

### Secure Password Generation

Generates a random password with uppercase and lowercase letters, digits, and symbols. The length can be selected from 16 to 128 characters (default 24). The generated password is displayed once and is not saved by CRYPTEX.

## Project Structure

```text
src\com\cryptex\
|-- Main.java
|-- menu\ConsoleMenu.java
|-- encryption\
|   |-- AESEncryption.java
|   |-- CaesarCipher.java
|   |-- CryptoService.java
|   |-- EncryptionAlgorithm.java
|   `-- VigenereCipher.java
`-- utilities\
    |-- FileHandler.java
    `-- KeyGeneratorUtil.java
tests\com\cryptex\AllTests.java
run.bat
README.md
```

## Limitations

- Password-based security depends on the strength and secrecy of the chosen password. Lost passwords cannot be recovered.
- Java cannot guarantee complete erasure of every in-memory copy of a password or plaintext.
- Caesar and Vigenere provide no meaningful modern security and operate only on English letters.
- Text files are read and written in full using UTF-8; very large files may require substantial memory.
- Console text entry is one line per operation. Use file input for multiline text.
- The versioned AES output format is specific to CRYPTEX; keep the prefix and payload intact for decryption.

## Testing

Run `run.bat test`. The dependency-free test harness checks AES round trips, incorrect-password and tampered-data rejection, randomized AES output, Caesar and Vigenere round trips, empty input and invalid keys, punctuation and Unicode preservation, secure password generation, and UTF-8 file reading and writing.
