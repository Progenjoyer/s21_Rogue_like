package s21.domain.entity;

import s21.domain.entity.Items.Weapon;
import s21.domain.map.Field;

public class Player extends Character {

    private Weapon currentWeapon;
    private Backpack backpack;
    private int basePower;
    private int baseAgility;
    private int baseMaxHealth;

    public Player(int health, int maxHealth, int power, int agility, Position position, Field field) {
        super(health, maxHealth, power, agility, position, field);
        this.backpack = new Backpack();
        this.basePower = power;
        this.baseAgility = agility;
        this.baseMaxHealth = maxHealth;
    }

    @Override
    public int calculateDamage() {
        int baseDamage = power;
        if (currentWeapon != null) baseDamage += currentWeapon.getPowerBonus();

        double random = 0.8 + (Math.random() * 0.4);
        int finalDamage = (int) Math.round(baseDamage * random);

        return Math.max(1, finalDamage);
    }

    @Override
    public double calculateHitChance(Character target) {
        if (target == null || !target.isAlive()) {
            return 0.0;
        }
        //  50% + (ловкость атакующего - ловкость цели)
        double hitChance = 50.0 + (this.agility - target.getAgility());

        return Math.max(5.0, Math.min(95.0, hitChance));
    }

    public void move() {
        super.moveCharacter();
    }

    public void increaseMaxHealth(int amount) {
        this.maxHealth += amount;
        this.health += amount;
    }

    public Weapon getCurrentWeapon() {
        return currentWeapon;
    }

    public Backpack getBackpack() {
        return backpack;
    }

    public void setCurrentWeapon(Weapon currentWeapon) {
        this.currentWeapon = currentWeapon;
    }

    @Override
    public void setPower(int power) {
        this.power = power;
        this.basePower = power; // обновляем базу
    }

    @Override
    public void setAgility(int agility) {
        this.agility = agility;
        this.baseAgility = agility; // обновляем базу
    }

    @Override
    public void setMaxHealth(int maxHealth) {
        int oldMax = this.maxHealth;
        this.maxHealth = maxHealth;
        this.baseMaxHealth = maxHealth; // обновляем базу

        if (maxHealth > oldMax) {
            this.health += (maxHealth - oldMax);
        }
    }

    public void addTempPower(int bonus) {
        this.power = this.basePower + bonus;
    }

    public void addTempAgility(int bonus) {
        this.agility = this.baseAgility + bonus;
    }

    public void addTempHealth(int bonus) {
        this.maxHealth = this.baseMaxHealth + bonus;
        this.health = this.baseMaxHealth + bonus;
    }

    public void resetTempEffects() {
        this.power = this.basePower;
        this.agility = this.baseAgility;
        this.maxHealth = this.baseMaxHealth;
        this.health = Math.min(this.health, this.maxHealth);
    }

    public int getBasePower() {
        return basePower;
    }

    public int getBaseAgility() {
        return baseAgility;
    }

    public int getBaseMaxHealth() {
        return baseMaxHealth;
    }

    @Override
    public String getDisplaySymbol() {
        return "@";
    }
}
