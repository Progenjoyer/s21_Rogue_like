package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;
import s21.domain.utill.Utillity;

public class Scroll extends Item {

    public Scroll(int value, Position position) {

        super(ItemType.SCROLL, value, position);
    }

    @Override
    public void useItem(Player player) {
        int randomNum = Utillity.random(1, 3);

        switch (randomNum) {
            case 1 -> {
                player.setPower(player.getBasePower() + getValue());
                System.out.println("Свиток увеличил силу на " + getValue());
            }
            case 2 -> {
                player.setAgility(player.getBaseAgility() + getValue());
                System.out.println("Свиток увеличил ловкость на " + getValue());
            }
            case 3 -> {
                player.setMaxHealth(player.getBaseMaxHealth() + getValue());
                System.out.println("Свиток увеличил макс. здоровье на " + getValue());
            }
        }
    }
}
