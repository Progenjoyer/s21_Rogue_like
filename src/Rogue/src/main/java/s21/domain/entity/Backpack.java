package s21.domain.entity;

import s21.domain.entity.Items.Item;

import java.util.ArrayList;
import java.util.List;

public class Backpack {

    private static final int MAX_ITEMS_PER_TYPE = 9;
    private final List<Item> food = new ArrayList<>();
    private final List<Item> potions = new ArrayList<>();
    private final List<Item> scrolls = new ArrayList<>();
    private final List<Item> weapons = new ArrayList<>();
    private int gold = 0;

    public Backpack() {
    }

    public boolean addItem(Item item) {
        return switch (item.getType()) {
            case WEAPON -> addToCategory(weapons, item);
            case FOOD -> addToCategory(food, item);
            case POTION -> addToCategory(potions, item);
            case SCROLL -> addToCategory(scrolls, item);
        };
    }

    private boolean addToCategory(List<Item> category, Item item) {
        if (category.size() < MAX_ITEMS_PER_TYPE) {
            category.add(item);
            return true;
        }
        return false;
    }

    public void addGold(int amount) {
        gold += amount;
    }

    public void useItem(Player player, Item.ItemType type, int index) {
        List<Item> category = getCategoryByType(type);
        if (index >= 0 && index < category.size()) {
            Item item = category.get(index);
            item.useItem(player);

            if (item.getType() == Item.ItemType.FOOD || item.getType() == Item.ItemType.POTION || item.getType() == Item.ItemType.SCROLL) {
                category.remove(index);
            }
        }
    }

    private List<Item> getCategoryByType(Item.ItemType type) {
        return switch (type) {
            case WEAPON -> weapons;
            case FOOD -> food;
            case POTION -> potions;
            case SCROLL -> scrolls;
            default -> new ArrayList<>();
        };
    }

    public int getGold() {
        return gold;
    }

    public int size() {
        return weapons.size() + food.size() + potions.size() + scrolls.size();
    }

    public List<Item> getFood() {
        return food;
    }

    public List<Item> getPotions() {
        return potions;
    }

    public List<Item> getScrolls() {
        return scrolls;
    }

    public List<Item> getWeapons() {
        return weapons;
    }


//    public boolean isFull() {
//        return items.size() >= MAX_ITEMS;
//    }
//
//    public List<Item> getAllItems() {
//        return new ArrayList<>(items);
//    }
}
