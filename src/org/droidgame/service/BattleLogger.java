package org.droidgame.service;

import org.droidgame.model.droids.Droid;

import java.io.*;
import java.util.List;

/**
 * Керує записом логу бою у файл та його відтворенням.
 */
public class BattleLogger {

    /**
     * Записує лог (список рядків) у файл.
     */
    public static void saveLogToFile(List<String> log, String filename) {
        // Видаляємо ANSI-коди перед записом у файл, щоб він був чистим
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (String line : log) {
                // Регулярний вираз для видалення ANSI-кодів
                String cleanLine = line.replaceAll("\u001B\\[[;\\d]*m", "");
                writer.write(cleanLine);
                writer.newLine();
            }
            System.out.println(Droid.ANSI_GREEN + "Бій успішно збережено у файл: " + filename + Droid.ANSI_RESET);
        } catch (IOException e) {
            System.err.println("Помилка при збереженні логу: " + e.getMessage());
        }
    }

    /**
     * Зчитує лог з файлу та відтворює його в консолі.
     */
    public static void replayLogFromFile(String filename) {
        System.out.println("\n--- ВІДТВОРЕННЯ БОЮ З ФАЙЛУ: " + filename + " ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Додаємо кольори для красивого відтворення
                String coloredLine = colorizeLogLine(line);
                System.out.println(coloredLine);
                // Робимо паузу для ефекту "відтворення"
                Thread.sleep(200); // 200 мілісекунд
            }
            System.out.println("--- ВІДТВОРЕННЯ ЗАВЕРШЕНО ---");
        } catch (FileNotFoundException e) {
            System.err.println("Помилка: Файл логу не знайдено: " + filename);
        } catch (IOException e) {
            System.err.println("Помилка при читанні логу: " + e.getMessage());
        } catch (InterruptedException e) {
            // Обробка переривання сну потоку
            Thread.currentThread().interrupt();
            System.err.println("Відтворення було перервано.");
        }
    }

    /**
     * Допоміжний метод для розфарбовування логу при відтворенні.
     */
    private static String colorizeLogLine(String line) {
        if (line.contains("атакує") || line.contains("шкоди")) {
            return Droid.ANSI_YELLOW + line + Droid.ANSI_RESET;
        } else if (line.contains("лікує") || line.contains("лікування")) {
            return Droid.ANSI_GREEN + line + Droid.ANSI_RESET;
        } else if (line.contains("ПЕРЕМОЖЕНИЙ")) {
            return Droid.ANSI_RED + line + Droid.ANSI_RESET;
        } else if (line.startsWith("-----") || line.startsWith("---")) {
            return Droid.ANSI_BLUE + line + Droid.ANSI_RESET;
        } else if (line.contains("ПЕРЕМОГА")) {
            return Droid.ANSI_GREEN + Droid.ANSI_YELLOW + line + Droid.ANSI_RESET;
        }
        return line;
    }
}