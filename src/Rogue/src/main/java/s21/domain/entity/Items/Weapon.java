package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;

public class Weapon extends Item {

    private int powerBonus;

    public Weapon(int powerBonus, Position position) {
        super(ItemType.WEAPON, 0, position);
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
