package s21.domain.entity.Items;

import s21.domain.entity.Player;

public class Scroll extends Item {

    public Scroll(int value) {
        super(ItemType.SCROLL, value);
    }

    @Override
    public void useItem(Player player) {
        player.setPower(getValue());
        player.setAgility(getValue());
        player.setMaxHealth(getValue());
    }
}
