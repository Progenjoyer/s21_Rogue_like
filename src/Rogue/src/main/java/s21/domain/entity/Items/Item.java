package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;

public abstract class Item {

    public enum ItemType {
        TREASURE, // Сокровища
        FOOD,     // Еда
        POTION,   // Эликсир
        SCROLL,   // Свиток
        WEAPON    // Оружие
    }

    protected ItemType type;
    protected int value;
    protected Position position;

    public Item(ItemType type, int value, Position position) {
        this.type = type;
        this.value = value;
        this.position = position;
    }

    public ItemType getType() {
        return type;
    }

    public int getValue() {
        return value;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public abstract void useItem(Player player);

}
