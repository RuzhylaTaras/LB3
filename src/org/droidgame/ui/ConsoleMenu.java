package org.droidgame.ui;

import org.droidgame.model.droids.*;
import org.droidgame.service.Battle;
import org.droidgame.service.BattleLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Керує консольним меню та всією взаємодією з користувачем.
 */
public class ConsoleMenu {

    private final List<Droid> droidPark = new ArrayList<>(); // "Парк" створених дроїдів
    private final Scanner scanner = new Scanner(System.in);
    private final Battle battleService = new Battle(); // Сервіс для проведення боїв

    /**
     * Запускає головний цикл меню.
     */
    public void start() {
        // Створимо кількох дроїдів для швидкого тестування
        droidPark.add(new TankDroid("T-1000"));
        droidPark.add(new AssaultDroid("R2-D2-Gunner"));
        droidPark.add(new SupportDroid("C-3PO-Medic"));
        droidPark.add(new AssaultDroid("HK-47"));

        while (true) {
            printMainMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleCreateDroid();
                    break;
                case "2":
                    handleShowDroids();
                    break;
                case "3":
                    handleStartOneVsOneBattle();
                    break;
                case "4":
                    handleStartTeamBattle();
                    break;
                case "5":
                    // Цей пункт об'єднаний з 3 і 4 (пропозиція зберегти після бою)
                    System.out.println("Порада: Запис пропонується автоматично після кожного бою.");
                    break;
                case "6":
                    handleReplayBattle();
                    break;
                case "0":
                    System.out.println("Дякуємо за гру! Вихід...");
                    return; // Вихід з циклу і методу
                default:
                    System.out.println(Droid.ANSI_RED + "Невідома команда. Спробуйте ще раз." + Droid.ANSI_RESET);
                    break;
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n===== ГОЛОВНЕ МЕНЮ ГРИ DROID BATTLE =====");
        System.out.println("1. Створити нового дроїда");
        System.out.println("2. Показати список створених дроїдів");
        System.out.println("3. Запустити бій 1 на 1");
        System.out.println("4. Запустити бій команда на команду");
        System.out.println("5. (Записати бій у файл - пропонується після бою)");
        System.out.println("6. Відтворити бій з файлу");
        System.out.println("0. Вийти з програми");
        System.out.print("Ваш вибір: ");
    }

    /**
     * Обробляє логіку створення нового дроїда.
     */
    private void handleCreateDroid() {
        System.out.println("\n--- Створення Дроїда ---");
        System.out.println("Оберіть тип дроїда:");
        System.out.println("1. TankDroid (150 HP, 10 Dmg, Броня)");
        System.out.println("2. AssaultDroid (100 HP, 25 Dmg, Крит. шанс)");
        System.out.println("3. SupportDroid (70 HP, 5 Dmg, Лікує)");
        System.out.print("Ваш вибір типу: ");
        String typeChoice = scanner.nextLine();

        System.out.print("Введіть ім'я для вашого дроїда: ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) {
            name = "Droid-" + (droidPark.size() + 1); // Ім'я за замовчуванням
        }

        Droid newDroid = null;
        switch (typeChoice) {
            case "1":
                newDroid = new TankDroid(name);
                break;
            case "2":
                newDroid = new AssaultDroid(name);
                break;
            case "3":
                newDroid = new SupportDroid(name);
                break;
            default:
                System.out.println(Droid.ANSI_RED + "Неправильний тип! Дроїда не створено." + Droid.ANSI_RESET);
                return;
        }

        droidPark.add(newDroid);
        System.out.println(Droid.ANSI_GREEN + "Успішно створено: " + newDroid + Droid.ANSI_RESET);
    }

    /**
     * Показує всіх дроїдів у "парку".
     */
    private void handleShowDroids() {
        System.out.println("\n--- Ваш Парк Дроїдів ---");
        if (droidPark.isEmpty()) {
            System.out.println("У вас ще немає створених дроїдів.");
        } else {
            for (int i = 0; i < droidPark.size(); i++) {
                System.out.printf("%d. %s\n", (i + 1), droidPark.get(i));
            }
        }
        System.out.println("-------------------------");
    }

    /**
     * Обробляє логіку бою 1-на-1.
     */
    private void handleStartOneVsOneBattle() {
        if (droidPark.size() < 2) {
            System.out.println(Droid.ANSI_RED + "Недостатньо дроїдів для бою! Створіть хоча б двох." + Droid.ANSI_RESET);
            return;
        }

        System.out.println("\n--- Бій 1 на 1: Оберіть бійців ---");
        Droid droid1 = selectDroid(droidPark, "Оберіть першого бійця (введіть номер):");
        if (droid1 == null) return; // Користувач скасував вибір

        // Створюємо тимчасовий список без першого дроїда, щоб не можна було обрати його ж
        List<Droid> opponents = new ArrayList<>(droidPark);
        opponents.remove(droid1);

        Droid droid2 = selectDroid(opponents, "Оберіть другого бійця (введіть номер):");
        if (droid2 == null) return;

        List<Droid> teamA = new ArrayList<>();
        teamA.add(droid1);
        List<Droid> teamB = new ArrayList<>();
        teamB.add(droid2);

        // Запускаємо бій
        List<String> battleLog = battleService.startTeamBattle(teamA, teamB);

        // Пропонуємо зберегти лог
        askToSaveLog(battleLog);
    }

    /**
     * Обробляє логіку командного бою.
     */
    private void handleStartTeamBattle() {
        if (droidPark.size() < 2) {
            System.out.println(Droid.ANSI_RED + "Недостатньо дроїдів для бою! Створіть хоча б двох." + Droid.ANSI_RESET);
            return;
        }

        System.out.println("\n--- Командний Бій: Формування Команд ---");
        // Створюємо копію парку, щоб можна було "забирати" дроїдів у команди
        List<Droid> availableDroids = new ArrayList<>(droidPark);

        List<Droid> teamA = selectTeam("Команда A", availableDroids);
        if (teamA.isEmpty()) {
            System.out.println("Скасування бою.");
            return;
        }

        List<Droid> teamB = selectTeam("Команда B", availableDroids);
        if (teamB.isEmpty()) {
            System.out.println("Скасування бою.");
            return;
        }

        // Запускаємо бій
        List<String> battleLog = battleService.startTeamBattle(teamA, teamB);

        // Пропонуємо зберегти лог
        askToSaveLog(battleLog);
    }

    /**
     * Обробляє логіку відтворення бою з файлу.
     */
    private void handleReplayBattle() {
        System.out.print("Введіть ім'я файлу для відтворення (напр., 'battle1.log'): ");
        String filename = scanner.nextLine();
        BattleLogger.replayLogFromFile(filename);
    }

    /**
     * Допоміжний метод: пропонує користувачу обрати одного дроїда зі списку.
     */
    private Droid selectDroid(List<Droid> availableDroids, String prompt) {
        if (availableDroids.isEmpty()) {
            System.out.println(Droid.ANSI_RED + "Немає доступних дроїдів для вибору." + Droid.ANSI_RESET);
            return null;
        }

        while (true) {
            System.out.println(prompt);
            for (int i = 0; i < availableDroids.size(); i++) {
                System.out.printf("%d. %s\n", (i + 1), availableDroids.get(i));
            }
            System.out.println("0. (Скасувати вибір)");
            System.out.print("Ваш вибір: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice == 0) {
                    return null; // Скасування
                }
                if (choice > 0 && choice <= availableDroids.size()) {
                    // Повертаємо обраного дроїда
                    return availableDroids.get(choice - 1);
                } else {
                    System.out.println(Droid.ANSI_RED + "Неправильний номер. Спробуйте ще раз." + Droid.ANSI_RESET);
                }
            } catch (NumberFormatException e) {
                System.out.println(Droid.ANSI_RED + "Будь ласка, введіть число." + Droid.ANSI_RESET);
            }
        }
    }

    /**
     * Допоміжний метод: дозволяє користувачу набрати команду.
     */
    private List<Droid> selectTeam(String teamName, List<Droid> availableDroids) {
        List<Droid> team = new ArrayList<>();
        System.out.printf("\n--- Формування '%s' ---\n", teamName);

        while (true) {
            Droid selected = selectDroid(availableDroids, "Оберіть дроїда для " + teamName + " (або '0' для завершення):");

            if (selected == null) {
                // Користувач ввів '0'
                if (team.isEmpty()) {
                    System.out.println("Команда не може бути пустою. Скасування вибору команди.");
                    // Повертаємо дроїдів, яких ми вже взяли, назад у пул
                    availableDroids.addAll(team);
                    return new ArrayList<>(); // Повертаємо пусту команду (скасування)
                }
                break; // Завершуємо формування команди
            }

            // Переміщуємо дроїда з доступних до команди
            team.add(selected);
            availableDroids.remove(selected);
            System.out.println(Droid.ANSI_GREEN + selected.getName() + " доданий до " + teamName + Droid.ANSI_RESET);
        }
        return team;
    }

    /**
     * Допоміжний метод: питає користувача, чи зберегти лог.
     */
    private void askToSaveLog(List<String> battleLog) {
        System.out.print("\nБажаєте зберегти лог бою у файл? (y/n): ");
        String choice = scanner.nextLine().trim().toLowerCase();
        if (choice.equals("y") || choice.equals("yes") || choice.equals("так")) {
            System.out.print("Введіть ім'я файлу (напр., 'battle.log'): ");
            String filename = scanner.nextLine().trim();
            if (filename.isEmpty()) {
                filename = "battle_" + System.currentTimeMillis() + ".log";
            }
            BattleLogger.saveLogToFile(battleLog, filename);
        }
    }
}