package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;

public class Potion extends Item {

    public Potion(int value, Position position) {
        super(ItemType.POTION, value, position);
    }

    @Override
    public void useItem(Player player) {
        // to do
    }
}
