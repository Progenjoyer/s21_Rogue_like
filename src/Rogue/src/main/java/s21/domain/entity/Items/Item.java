package s21.domain.entity.Items;

import s21.domain.entity.Player;

public abstract class Item {

    public enum ItemType {
        TREASURE, // Сокровища
        FOOD,     // Еда
        POTION,   // Эликсир
        SCROLL,   // Свиток
        WEAPON    // Оружие
    }

    private ItemType type;
    private int value;

    public Item(ItemType type, int value) {
        this.type = type;
        this.value = value;
    }

    public ItemType getType() {
        return type;
    }

    public int getValue() {
        return value;
    }

    public abstract void useItem(Player player);

}
