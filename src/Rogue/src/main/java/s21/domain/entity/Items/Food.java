package s21.domain.entity.Items;

import s21.domain.entity.Player;

public class Food extends Item {

    public Food(int value) {
        super(ItemType.FOOD, value);
    }

    @Override
    public void useItem(Player player) {
        player.takeHeal(getValue());
    }
}
