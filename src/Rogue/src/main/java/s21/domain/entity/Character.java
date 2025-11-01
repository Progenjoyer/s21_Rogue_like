package s21.domain.entity;

public abstract class Character {

    private int health;  // здоровье
    private int maxHealth;
    private int power;  // сила
    private int agility;  // ловкость
    //private Position position;
    //private Weapon currentWeapon;

    public Character(int health, int maxHealth, int power, int agility) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.power = power;
        this.agility = agility;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void takeDamage(int amount) {
        health -= amount;
        if (health < 0) health = 0;
    }

    public void takeHeal(int amount) {
        health += amount;
        if (health > maxHealth) health = maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getPower() {
        return power;
    }

    public int getAgility() {
        return agility;
    }
}
