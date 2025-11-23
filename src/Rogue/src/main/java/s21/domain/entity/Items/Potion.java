package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;
import s21.domain.utill.Utillity;

public class Potion extends Item {

    public Potion(int value, Position position) {
        super(ItemType.POTION, value, position);
    }

    @Override
    public void useItem(Player player) {
        int randomNum = Utillity.random(1, 3);

        switch (randomNum) {
            case 1 -> {
                player.addTempPower(getValue());
                System.out.println("Эликсир временно увеличил силу на " + getValue());
            }
            case 2 -> {
                player.addTempAgility(getValue());
                System.out.println("Эликсир временно увеличил ловкость на " + getValue());
            }
            case 3 -> {
                player.addTempHealth(getValue());
                System.out.println("Эликсир временно увеличил здоровье на " + getValue());
            }
        }
    }
}
