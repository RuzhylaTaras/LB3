package org.droidgame.model.droids;

import java.util.List;

/**
 * Штурмовий дроїд: висока шкода + шанс критичного удару.
 */
public class AssaultDroid extends Droid {

    private static final int CRIT_CHANCE = 25; // %

    public AssaultDroid(String name) {
        super(name, 100, 25);
    }

    @Override
    public String performTurn(List<Droid> allies, List<Droid> enemies) {
        // Завжди атакує випадкового ворога
        Droid target = enemies.get(random.nextInt(enemies.size()));

        if (random.nextInt(100) < CRIT_CHANCE) {
            // Критичний удар!
            int critDamage = this.damage * 2;
            return ANSI_RED + "КРИТИЧНИЙ УДАР! " + ANSI_RESET +
                    target.takeDamage(critDamage, this.name);
        } else {
            // Звичайна атака
            return this.attack(target);
        }
    }
}