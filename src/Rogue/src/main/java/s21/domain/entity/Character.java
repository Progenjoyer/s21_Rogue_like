package s21.domain.entity;

public abstract class Character {

    protected int health;  // здоровье
    protected int maxHealth;
    protected int power;  // сила
    protected int agility;  // ловкость
    protected Position position;

    public Character(int health, int maxHealth, int power, int agility, Position position) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.power = power;
        this.agility = agility;
        this.position = position;
    }

    public abstract int calculateDamage();

    public abstract double calculateHitChance(Character target);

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

    public void setHealth(int health) {
        this.health = Math.min(health, maxHealth);
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getAgility() {
        return agility;
    }

    public void setAgility(int agility) {
        this.agility = agility;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public abstract String getDisplaySymbol();
}
