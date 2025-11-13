package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;

public class Scroll extends Item {

    public Scroll(int value, Position position) {

        super(ItemType.SCROLL, value, position);
    }

    @Override
    public void useItem(Player player) {
        player.setPower(player.getPower() + getValue());
        player.setAgility(player.getAgility() + getValue());
        player.setMaxHealth(player.getMaxHealth() + getValue());
    }
}
