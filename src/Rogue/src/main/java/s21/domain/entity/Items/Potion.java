package s21.domain.entity.Items;

import s21.domain.entity.Player;

public class Potion extends Item {

    public Potion(int value) {
        super(ItemType.POTION, value);
    }

    @Override
    public void useItem(Player player) {
        // to do
    }
}
