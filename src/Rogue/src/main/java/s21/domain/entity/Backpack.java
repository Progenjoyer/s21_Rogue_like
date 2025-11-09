package s21.domain.entity;

import s21.domain.entity.Items.Item;

import java.util.ArrayList;
import java.util.List;

public class Backpack {

    private static final int MAX_ITEMS = 9;
    private final List<Item> items = new ArrayList<>();
    private int gold = 0;

    public Backpack() {
    }

    public void addItem(Item item) {
        if (item.getType() == Item.ItemType.TREASURE) {
            gold += item.getValue();
        } else {
            if (items.size() < MAX_ITEMS) items.add(item);
        }
    }

    public void useItem(Player player, int index) {
        if (index > 1 && index <= items.size()) {
            Item item = items.get(index - 1);
            item.useItem(player);

            if (item.getType() == Item.ItemType.FOOD || item.getType() == Item.ItemType.POTION || item.getType() == Item.ItemType.SCROLL) {
                items.remove(index - 1);
            }
        }
    }

    public int getGold() {
        return gold;
    }

    public int size() {
        return items.size();
    }

    public boolean isFull() {
        return items.size() >= MAX_ITEMS;
    }
}
