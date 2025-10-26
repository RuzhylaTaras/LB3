package org.droidgame;

import org.droidgame.ui.ConsoleMenu;

/**
 * Головний клас для запуску гри.
 */
public class Main {
    public static void main(String[] args) {
        ConsoleMenu menu = new ConsoleMenu();
        menu.start();
    }
}