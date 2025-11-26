package s21.datalayer;

import s21.domain.entity.Backpack;
import s21.domain.entity.Enemy;
import s21.domain.entity.Items.Food;
import s21.domain.entity.Items.Potion;
import s21.domain.entity.Items.Scroll;
import s21.domain.entity.Items.Weapon;
import s21.domain.entity.Player;
import s21.domain.map.Field;
import s21.domain.map.Room;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Utillity;

import java.util.*;

public class GameData {

    private CellTypes[][] field;
    private CellTypes[][] seeField;
    private CellTypes[][] toPrint;

    private Map<Integer, Room> rooms;
    private Set<Integer> connections;
    private List<List<int[]>> corridors;

    private ArrayList<Enemy> enemies;
    private ArrayList<Weapon> weapons;
    private ArrayList<Food> food;
    private ArrayList<Scroll> scrolls;
    private ArrayList<Potion> potions;
    private int gold;
    private Player player;
    private int level;

    public GameData() {
        this.rooms = new HashMap<>();
        this.connections = new HashSet<>();
        this.corridors = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.weapons = new ArrayList<>();
        this.food = new ArrayList<>();
        this.scrolls = new ArrayList<>();
        this.potions = new ArrayList<>();
        this.level = 1;
        this.gold = 0;
    }

    public void updateFromField(Field field) {
        this.level = field.getLevel();

        this.field = Utillity.copyField(field.getField());
        this.seeField = Utillity.copyField(field.getSeeField());
        this.toPrint = Utillity.copyField(field.getToPrintField());

        this.rooms = new HashMap<>(field.getRooms());
        this.connections = new HashSet<>(field.getConnections());

        this.corridors = new ArrayList<>();
        for (List<int[]> path : field.getCorridors()) {
            List<int[]> newPath = new ArrayList<>();
            for (int[] p : path) newPath.add(p.clone());
            this.corridors.add(newPath);
        }

        this.enemies = new ArrayList<>(field.getEnemies());
        this.weapons = new ArrayList<>(field.getWeapons());
        this.food = new ArrayList<>(field.getFood());
        this.scrolls = new ArrayList<>(field.getScrolls());
        this.potions = new ArrayList<>(field.getPotions());
        this.gold = field.getPlayer().getBackpack().getGold();
        this.player = field.getPlayer();
    }

    public void restoreToField(Field field) {
        field.setLevel(this.level);
        field.setField(Utillity.copyField(this.field));
        field.setSeeField(Utillity.copyField(this.seeField));
        field.setToPrint(Utillity.copyField(this.toPrint));
        field.getRooms().clear();
        field.getRooms().putAll(this.rooms);
        field.getConnections().clear();
        field.getConnections().addAll(this.connections);
        field.getCorridors().clear();
        for (List<int[]> path : this.corridors) {
            List<int[]> newPath = new ArrayList<>();
            for (int[] p : path) newPath.add(p.clone());
            field.getCorridors().add(newPath);
        }
        Player p = this.player;
        p.setField(field);
        field.setPlayer(p);
        field.getEnemies().clear();
        for (Enemy e : this.enemies) {
            e.setField(field);
            field.setEnemy(e);
        }
        field.getWeapons().clear();
        field.getWeapons().addAll(this.weapons);
        field.getFood().clear();
        field.getFood().addAll(this.food);
        field.getScrolls().clear();
        field.getScrolls().addAll(this.scrolls);
        field.getPotions().clear();
        field.getPotions().addAll(this.potions);
        fillBackpack(field.getPlayer());
    }

    public void fillBackpack(Player player) {
        if (player.getBackpack() == null) {
            player.setBackpack(new Backpack());
        }
        Backpack bp = player.getBackpack();
        bp.getWeapons().clear();
        bp.getWeapons().addAll(this.weapons);
        bp.getFood().clear();
        bp.getFood().addAll(this.food);
        bp.getPotions().clear();
        bp.getPotions().addAll(this.potions);
        bp.getScrolls().clear();
        bp.getScrolls().addAll(this.scrolls);
        bp.addGold(this.gold);
    }


    public CellTypes[][] getField() { return field; }
    public void setField(CellTypes[][] field) { this.field = field; }

    public CellTypes[][] getSeeField() { return seeField; }
    public void setSeeField(CellTypes[][] seeField) { this.seeField = seeField; }

    public CellTypes[][] getToPrint() { return toPrint; }
    public void setToPrint(CellTypes[][] toPrint) { this.toPrint = toPrint; }

    public Map<Integer, Room> getRooms() { return rooms; }
    public void setRooms(Map<Integer, Room> rooms) { this.rooms = rooms; }

    public Set<Integer> getConnections() { return connections; }
    public void setConnections(Set<Integer> connections) { this.connections = connections; }

    public List<List<int[]>> getCorridors() { return corridors; }
    public void setCorridors(List<List<int[]>> corridors) { this.corridors = corridors; }

    public ArrayList<Enemy> getEnemies() { return enemies; }
    public void setEnemies(ArrayList<Enemy> enemies) { this.enemies = enemies; }

    public ArrayList<Weapon> getWeapons() { return weapons; }
    public void setWeapons(ArrayList<Weapon> weapons) { this.weapons = weapons; }

    public ArrayList<Food> getFood() { return food; }
    public void setFood(ArrayList<Food> food) { this.food = food; }

    public ArrayList<Scroll> getScrolls() { return scrolls; }
    public void setScrolls(ArrayList<Scroll> scrolls) { this.scrolls = scrolls; }

    public ArrayList<Potion> getPotions() { return potions; }
    public void setPotions(ArrayList<Potion> potions) { this.potions = potions; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
}
