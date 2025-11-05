package s21.domain.entity;

import s21.domain.entity.Items.Weapon;

public class Player extends Character {

    private Weapon currentWeapon;
    private Backpack backpack;

    public Player(int health, int maxHealth, int power, int agility) {
        super(health, maxHealth, power, agility);
        this.backpack = new Backpack();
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
}
