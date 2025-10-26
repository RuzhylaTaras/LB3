package org.droidgame.service;

import org.droidgame.model.droids.Droid;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Керує логікою проведення боїв.
 */
public class Battle {

    /**
     * Запускає бій команда-на-команду (або 1-на-1, якщо в командах по 1 дроїду).
     * Повертає повний лог бою.
     */
    public List<String> startTeamBattle(List<Droid> teamA, List<Droid> teamB) {
        List<String> battleLog = new ArrayList<>();

        // Скидаємо здоров'я всім учасникам про всяк випадок
        teamA.forEach(Droid::reset);
        teamB.forEach(Droid::reset);

        battleLog.add("----- БІЙ РОЗПОЧАТО! -----");
        battleLog.add("Команда A:");
        teamA.forEach(d -> battleLog.add(d.toString()));
        battleLog.add("Команда B:");
        teamB.forEach(d -> battleLog.add(d.toString()));
        battleLog.add("--------------------------");

        int round = 1;
        // Цикл бою: триває, поки обидві команди не пусті
        while (!teamA.isEmpty() && !teamB.isEmpty()) {
            String roundLog = "\n----- Раунд " + round + " -----";
            System.out.println(roundLog);
            battleLog.add(roundLog);

            // 1. Хід Команди A
            battleLog.add("--- Хід Команди A ---");
            System.out.println("--- Хід Команди A ---");
            // Використовуємо ітератор, щоб безпечно видаляти дроїдів під час ходу
            for (Droid attacker : new ArrayList<>(teamA)) {
                if (!attacker.isAlive()) continue; // Пропускаємо, якщо дроїда вже вбили в цьому раунді
                if (teamB.isEmpty()) break; // Ворогів не лишилось

                // Поліморфізм: дроїд сам вирішує, що робити
                String turnLog = attacker.performTurn(teamA, teamB);
                System.out.println(turnLog); // Показываем "живий" лог
                battleLog.add(turnLog);

                // Перевіряємо, чи хтось з ворогів не загинув
                removeDeadDroids(teamB, battleLog);
            }

            if (teamB.isEmpty()) break; // Команда A перемогла

            // 2. Хід Команди B
            battleLog.add("--- Хід Команди B ---");
            System.out.println("--- Хід Команди B ---");
            for (Droid attacker : new ArrayList<>(teamB)) {
                if (!attacker.isAlive()) continue;
                if (teamA.isEmpty()) break;

                String turnLog = attacker.performTurn(teamB, teamA);
                System.out.println(turnLog);
                battleLog.add(turnLog);

                removeDeadDroids(teamA, battleLog);
            }

            round++;
        }

        // 3. Визначення переможця
        String result;
        if (teamA.isEmpty()) {
            result = "ПЕРЕМОГА КОМАНДИ B!";
        } else {
            result = "ПЕРЕМОГА КОМАНДИ A!";
        }

        System.out.println("\n----- БІЙ ЗАВЕРШЕНО! -----");
        System.out.println(result);
        battleLog.add("\n----- БІЙ ЗАВЕРШЕНО! -----");
        battleLog.add(result);

        return battleLog;
    }

    /**
     * Допоміжний метод для видалення мертвих дроїдів зі списку.
     */
    private void removeDeadDroids(List<Droid> team, List<String> log) {
        Iterator<Droid> iterator = team.iterator();
        while (iterator.hasNext()) {
            Droid droid = iterator.next();
            if (!droid.isAlive()) {
                String deadLog = String.format("  %s%s ПЕРЕМОЖЕНИЙ!%s", Droid.ANSI_RED, droid.getName(), Droid.ANSI_RESET);
                System.out.println(deadLog);
                log.add(deadLog);
                iterator.remove(); // Безпечне видалення
            }
        }
    }
}