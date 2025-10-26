package org.droidgame.model.droids;

import java.util.List;

/**
 * Дроїд підтримки: лікує союзника з найменшим % HP.
 */
public class SupportDroid extends Droid {

    private static final int HEAL_AMOUNT = 20;

    public SupportDroid(String name) {
        super(name, 70, 5);
    }

    @Override
    public String performTurn(List<Droid> allies, List<Droid> enemies) {
        // Додаткове завдання: розумна поведінка
        // Знаходимо союзника з найменшим відсотком здоров'я
        Droid mostWoundedAlly = null;
        double lowestHpPerc = 1.0;

        for (Droid ally : allies) {
            if (ally.getHealthPercentage() < lowestHpPerc) {
                lowestHpPerc = ally.getHealthPercentage();
                mostWoundedAlly = ally;
            }
        }

        // Якщо знайшли кого лікувати (і він не повністю здоровий)
        if (mostWoundedAlly != null && mostWoundedAlly.getHealth() < mostWoundedAlly.getMaxHealth()) {
            // Лікуємо його
            return String.format("  %s%s активує протокол лікування!%s %s",
                    ANSI_GREEN, this.name, ANSI_RESET, mostWoundedAlly.heal(HEAL_AMOUNT));
        } else {
            // Якщо нікого лікувати, просто атакуємо
            Droid target = enemies.get(random.nextInt(enemies.size()));
            return this.attack(target);
        }
    }
}