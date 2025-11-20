package s21.datalayer;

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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    private Player player;
    private int level;
    
    public GameData(Field field) {
        this.rooms = new HashMap<>();
        this.connections = new HashSet<>();
        this.corridors = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.weapons = new ArrayList<>();
        this.food = new ArrayList<>();
        this.scrolls = new ArrayList<>();
        this.potions = new ArrayList<>();
        this.field = new CellTypes[0][0];
        this.seeField = new CellTypes[0][0];
        this.toPrint = new CellTypes[0][0];
        this.level = 1;
        updateGameData(field);
    }
    
    public void updateGameData(Field field) {
        this.level = field.getLevel();
        this.field = Utillity.copyField(field.getField());
        this.seeField = Utillity.copyField(field.getSeeField());
        this.toPrint = Utillity.copyField(field.getToPrintField());
        this.rooms.clear();
        this.rooms.putAll(field.getRooms());
        this.connections.clear();
        this.connections.addAll(field.getConnections());
        this.corridors.clear();
        for (List<int[]> path : field.getCorridors()) {
            List<int[]> copiedPath = new ArrayList<>();
            for (int[] point : path) {
                copiedPath.add(point.clone());
            }
            this.corridors.add(copiedPath);
        }
        this.enemies.clear();
        this.enemies.addAll(field.getEnemies());
        this.weapons.clear();
        this.weapons.addAll(field.getWeapons());
        this.food.clear();
        this.food.addAll(field.getFood());
        this.scrolls.clear();
        this.scrolls.addAll(field.getScrolls());
        this.potions.clear();
        this.potions.addAll(field.getPotions());
        this.player = field.getPlayer();
    }

   
    public void setFromGameData(Field field) {
        if (this.field != null) {
            for (int y = 0; y < Math.min(field.getField().length, this.field.length); y++) {
                System.arraycopy(this.field[y], 0, field.getField()[y], 0, Math.min(field.getField()[y].length, this.field[y].length));
            }
        }
        if (this.seeField != null) {
            for (int y = 0; y < Math.min(field.getSeeField().length, this.seeField.length); y++) {
                System.arraycopy(this.seeField[y], 0, field.getSeeField()[y], 0, Math.min(field.getSeeField()[y].length, this.seeField[y].length));
            }
        }
        if (this.toPrint != null) {
            for (int y = 0; y < Math.min(field.getToPrintField().length, this.toPrint.length); y++) {
                System.arraycopy(this.toPrint[y], 0, field.getToPrintField()[y], 0, Math.min(field.getToPrintField()[y].length, this.toPrint[y].length));
            }
        }
        field.getRooms().clear();
        field.getRooms().putAll(this.rooms);
        field.getConnections().clear();
        field.getConnections().addAll(this.connections);
        field.getCorridors().clear();
        field.getCorridors().addAll(this.corridors);
        field.getEnemies().clear();
        field.getEnemies().addAll(this.enemies);
        field.getWeapons().clear();
        field.getWeapons().addAll(this.weapons);
        field.getFood().clear();
        field.getFood().addAll(this.food);
        field.getScrolls().clear();
        field.getScrolls().addAll(this.scrolls);
        field.getPotions().clear();
        field.getPotions().addAll(this.potions);
        field.setPlayer(this.player);
    }
}