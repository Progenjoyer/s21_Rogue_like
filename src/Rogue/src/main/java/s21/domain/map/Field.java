package s21.domain.map;

import s21.domain.entity.*;
import s21.domain.entity.Items.*;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;
import s21.domain.utill.Utillity;

import javax.swing.*;
import java.util.*;

public class Field {
    private final CellTypes[][] field;
    private final CellTypes[][] seeField;
    private final CellTypes[][] toPrint;
    private final Map<Integer, Room> rooms;
    private final Set<Integer> connections;
    private final List<List<int[]>> corridors;
    private ArrayList<Enemy> enemies;
    private ArrayList<Weapon> weapons;
    private ArrayList<Food>  food;
    private ArrayList<Scroll> scrolls;
    private ArrayList<Potion> potions;
    private Player player;
    private int level;

    public Field() {
        rooms = new HashMap<>();
        field = new CellTypes[Utillity.GAME_HEIGHT][Utillity.GAME_WIDTH];
        seeField = new CellTypes[Utillity.GAME_HEIGHT][Utillity.GAME_WIDTH];
        toPrint = new CellTypes[Utillity.GAME_HEIGHT][Utillity.GAME_WIDTH];
        connections = new HashSet<>();
        corridors  = new ArrayList<>();
        enemies = new ArrayList<>();
        weapons = new ArrayList<>();
        food = new ArrayList<>();
        scrolls = new ArrayList<>();
        potions = new ArrayList<>();
        level = 1;
    }

    public void updateField() {
        initField();
        for (Room room : getRooms().values()) {
            addRoomToField(room);
        }
        addCorridorsToField();
        startPlayerPosition();
        addEnemiesToField();
        addWeaponsToField();
        addFoodToField();
        addScrollsToField();
        addPotionsToField();
    }

    public void initField() {
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                field[y][x] = CellTypes.EMPTY;
            }
        }
    }

    public void addRoomToField(Room room) {
        for (int y = room.getY(); y < room.getY() + room.getHeight(); y++) {
            for (int x = room.getX(); x < room.getX() + room.getWidth(); x++) {
                field[y][x] = CellTypes.ROOM;
            }
        }
        for (Door door : room.getDoors()) {
            field[door.y][door.x] = CellTypes.DOOR;
        }
    }

    public void addCorridorToField(List<int[]> path) {
        for (int[] point : path) {
            int x = point[0];
            int y = point[1];
            if (field[y][x] != CellTypes.DOOR) {
                field[y][x] = CellTypes.ROAD;
            }
        }
    }

    public void addCorridorsToField() {
        for (List<int[]> path : corridors) {
            addCorridorToField(path);
        }
    }

    public void addEnemiesToField() {
        for (Enemy enemy : enemies) {
            int x = enemy.getPosition().x();
            int y = enemy.getPosition().y();
            switch (enemy.getType()) {
                case ZOMBIE -> field[y][x] = CellTypes.ZOMBIE;
                case OGRE -> field[y][x] = CellTypes.OGRE;
                case VAMPIRE -> field[y][x] = CellTypes.VAMPIRE;
                case GHOST -> field[y][x] = CellTypes.GHOST;
                case SNAKE -> field[y][x] = CellTypes.SNAKE;
            }
        }
    }

    public void addWeaponsToField() {
        for (Weapon weapon : weapons) {
            int x = weapon.getPosition().x();
            int y = weapon.getPosition().y();
            field[y][x] = CellTypes.WEAPON;
        }
    }

    public void addPotionsToField() {
        for (Potion potion : potions) {
            int x = potion.getPosition().x();
            int y = potion.getPosition().y();
            field[y][x] = CellTypes.POTION;
        }
    }

    public void addScrollsToField() {
        for (Scroll scroll : scrolls) {
            int x = scroll.getPosition().x();
            int y = scroll.getPosition().y();
            field[y][x] = CellTypes.SCROLL;
        }
    }

    public void addFoodToField() {
        for (Food cfood : food) {
            int x = cfood.getPosition().x();
            int y = cfood.getPosition().y();
            field[y][x] = CellTypes.FOOD;
        }
    }
    // ошибки потом исправлю
    public void startPlayerPosition() {
        for (Room room : rooms.values()) {
            if (room.getStartRoom()) {
                int startX = room.getX() + room.getWidth() / 2;
                int startY = room.getY() + room.getHeight() / 2;
                if (player == null) {
                    player = new Player(2, 2, 2, 2, new Position(startX, startY), this);
                    field[player.getPosition().y()][player.getPosition().x()] = CellTypes.PERSON;
                    //player = new Player();
                } else {
                    player.setPosition(new Position(startX, startY));
                    field[player.getPosition().y()][player.getPosition().x()] = CellTypes.PERSON;
                    field[startY][startY] = CellTypes.PERSON;
                }
            }
            if (room.getEndRoom()) {
                int posX = room.getX() + room.getWidth() / 2;
                int posY = room.getY() + room.getHeight() / 2;
                field[posY][posX] = CellTypes.NEXT_LEVEL;
            }
        }
    }

    public void movePlayer(Direction direction) {
        Position oldPosition = player.getPosition();
        player.setDirection(direction);
        player.move();

        Position newPosition = player.getPosition();
        if (!oldPosition.equals(newPosition)) {
            checkPickUpItem(newPosition);
        }
    }

    public void checkPickUpItem(Position position) {
        Item item = getItemAtCell(position.x(), position.y());
        if (item != null && player.getBackpack().addItem(item)) {
            removeItem(item);
            System.out.println("Подобран предмет: " + item.getType());
        }
    }

    public void moveCreatures() {
        for (Enemy enemy : enemies) {
            enemy.move();
        }
    }

    public Item getItemAtCell(int x, int y) {
        for (Weapon weapon : weapons) {
            if (weapon.getPosition().x() == x && weapon.getPosition().y() == y) {
                return weapon;
            }
        }
        for (Food foodItem : food) {
            if (foodItem.getPosition().x() == x && foodItem.getPosition().y() == y) {
                return foodItem;
            }
        }
        for (Potion potion : potions) {
            if (potion.getPosition().x() == x && potion.getPosition().y() == y) {
                return potion;
            }
        }
        for (Scroll scroll : scrolls) {
            if (scroll.getPosition().x() == x && scroll.getPosition().y() == y) {
                return scroll;
            }
        }
        return null;
    }

    public boolean isItemCell(int x, int y) {
        CellTypes cell = field[y][x];
        return cell == CellTypes.WEAPON || cell == CellTypes.FOOD ||
                cell == CellTypes.POTION || cell == CellTypes.SCROLL ||
                cell == CellTypes.GOLD;
    }

    public void removeItem(Item item) {
        if (item instanceof Weapon) weapons.remove(item);
        else if (item instanceof Food) food.remove(item);
        else if (item instanceof Potion) potions.remove(item);
        else if (item instanceof Scroll) scrolls.remove(item);

        field[item.getPosition().y()][item.getPosition().x()] = CellTypes.ROOM;
    }

    public Player getPlayer() { return player;}
    public int getLevel() {
        return level;
    }

    public CellTypes[][] getField() {
        return field;
    }
    public Map<Integer, Room> getRooms() {
        return rooms;
    }
    public List<List<int[]>> getCorridors() {
        return corridors;
    }
    public Set<Integer> getConnections() { return connections; }
    public CellTypes getCell(int x, int y) { return field[y][x];}
    public ArrayList<Enemy> getEnemies() { return enemies;}
    public ArrayList<Weapon> getWeapons() { return weapons;}
    public ArrayList<Food> getFood() { return food;}
    public ArrayList<Scroll> getScrolls() { return scrolls;}
    public ArrayList<Potion> getPotions() { return potions;}
}
