package org.droidgame.model.droids;

import java.util.List;

/**
 * Дроїд-танк: багато здоров'я + пасивне зменшення шкоди.
 */
public class TankDroid extends Droid {

    private static final double DAMAGE_REDUCTION = 0.2; // 20%

    public TankDroid(String name) {
        super(name, 150, 10);
    }

    @Override
    public String performTurn(List<Droid> allies, List<Droid> enemies) {
        // Танк просто атакує випадкового ворога
        Droid target = enemies.get(random.nextInt(enemies.size()));
        return this.attack(target);
    }

    @Override
    public String takeDamage(int damageAmount, String attackerName) {
        // Додаткове завдання: Танк зменшує вхідну шкоду
        int reducedDamage = (int) (damageAmount * (1.0 - DAMAGE_REDUCTION));
        String log = super.takeDamage(reducedDamage, attackerName);
        return log + String.format(" (%sБроня %s заблокувала %d шкоди!%s)",
                ANSI_BLUE, this.name, (damageAmount - reducedDamage), ANSI_RESET);
    }
}