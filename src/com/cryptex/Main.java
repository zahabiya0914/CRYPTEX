package com.cryptex;

import com.cryptex.menu.ConsoleMenu;
import java.io.IOException;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            new ConsoleMenu().run();
        } catch (IOException exception) {
            System.err.println("Terminal input failed: " + exception.getMessage());
        }
    }
}