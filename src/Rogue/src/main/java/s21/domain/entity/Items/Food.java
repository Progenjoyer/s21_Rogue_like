package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;

public class Food extends Item {

    public Food(int value, Position position) {

        super(ItemType.FOOD, value, position);
    }

    @Override
    public void useItem(Player player) {
        player.takeHeal(getValue());
    }
}
