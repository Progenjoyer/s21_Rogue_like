package s21.domain.entity.Items;

import s21.domain.entity.Player;

public class Weapon extends Item {
    public Weapon(int value) {
        super(ItemType.WEAPON, value);
    }

    @Override
    public void useItem(Player player) {
       player.setCurrentWeapon(this);
    }
}
