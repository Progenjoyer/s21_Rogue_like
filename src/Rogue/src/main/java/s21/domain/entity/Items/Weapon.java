package s21.domain.entity.Items;

import s21.domain.entity.Player;

public class Weapon extends Item {

    private int powerBonus;

    public Weapon(int powerBonus) {
        super(ItemType.WEAPON, 0);
        this.powerBonus = powerBonus;
    }

    @Override
    public void useItem(Player player) {
       player.setCurrentWeapon(this);
    }

    public int getPowerBonus() {
        return powerBonus;
    }
}
