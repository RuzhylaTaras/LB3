package org.droidgame.model.droids;

import java.util.List;
import java.util.Random;

/**
 * Абстрактний базовий клас для всіх дроїдів.
 * Використовуємо 'abstract', бо не можна створити "просто" дроїда,
 * а лише його конкретний тип (Танк, Штурмовик тощо).
 */
public abstract class Droid {

    // Кольори для консолі (додаткове завдання)
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";

    protected String name;
    protected int health;
    protected int damage;
    protected int maxHealth;
    protected Random random = new Random(); // Для випадкових подій

    public Droid(String name, int health, int damage) {
        this.name = name;
        this.maxHealth = health;
        this.health = health;
        this.damage = damage;
    }

    /**
     * Головний метод дії дроїда за хід.
     * Кожен підклас реалізує свою унікальну поведінку.
     * Повертає рядок логу про те, що сталося.
     */
    public abstract String performTurn(List<Droid> allies, List<Droid> enemies);

    /**
     * Базова атака. Повертає рядок логу.
     */
    public String attack(Droid target) {
        int actualDamage = this.damage + random.nextInt(5) - 2; // ±2 до шкоди
        return target.takeDamage(actualDamage, this.name);
    }

    /**
     * Отримання шкоди. Повертає рядок логу.
     */
    public String takeDamage(int damageAmount, String attackerName) {
        this.health -= damageAmount;
        if (this.health < 0) {
            this.health = 0;
        }
        return String.format("  %s%s атакує %s, завдаючи %d шкоди!%s У %s залишилось %d/%d HP.",
                ANSI_YELLOW, attackerName, this.name, damageAmount, ANSI_RESET,
                this.name, this.health, this.maxHealth);
    }

    /**
     * Лікування дроїда. Повертає рядок логу.
     */
    public String heal(int amount) {
        this.health += amount;
        if (this.health > this.maxHealth) {
            this.health = this.maxHealth;
        }
        return String.format("  %s%s лікує себе (або союзника) на %d HP. Поточне здоров'я: %d/%d%s",
                ANSI_GREEN, this.name, amount, this.health, this.maxHealth, ANSI_RESET);
    }

    /**
     * Скидає здоров'я дроїда до максимального (для повторних боїв).
     */
    public void reset() {
        this.health = this.maxHealth;
    }

    // --- Гетери та стандартні методи ---

    public boolean isAlive() {
        return health > 0;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public double getHealthPercentage() {
        return (double) health / maxHealth;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (HP: %d/%d, Dmg: %d)",
                this.getClass().getSimpleName(), name, health, maxHealth, damage);
    }
}