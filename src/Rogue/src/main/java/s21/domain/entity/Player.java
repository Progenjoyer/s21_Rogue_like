package s21.domain.entity;

import s21.domain.entity.Items.Weapon;
import s21.domain.map.Field;

public class Player extends Character {

    private Weapon currentWeapon;
    private Backpack backpack;

    public Player(int health, int maxHealth, int power, int agility, Position position, Field field) {
        super(health, maxHealth, power, agility, position, field);
        this.backpack = new Backpack();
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
    public String getDisplaySymbol() {
        return "@";
    }
}
