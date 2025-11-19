package s21.domain.map;

import s21.domain.entity.*;
import s21.domain.entity.Items.Food;
import s21.domain.entity.Items.Potion;
import s21.domain.entity.Items.Scroll;
import s21.domain.entity.Items.Weapon;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;
import s21.domain.utill.Utillity;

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
        int startX = room.getX();
        int startY = room.getY();
        int width = room.getWidth();
        int height = room.getHeight();
        int endX = startX + width - 1;
        int endY = startY + height - 1;
        for (int y = startY; y <= endY; y++) {
            for (int x = startX; x <= endX; x++) {
                if (!Utillity.inRange(new Position(x, y))) continue;
                if (y == startY || y == endY ||
                        x == startX || x == endX) {
                    field[y][x] = CellTypes.WALL;
                }
            }
        }
        for (int y = startY + 1; y < endY; y++) {
            for (int x = startX + 1; x < endX; x++) {
                if (!Utillity.inRange(new Position(x, y))) continue;
                field[y][x] = CellTypes.ROOM;
            }
        }
        for (Door door : room.getDoors()) {
            if (Utillity.inRange(new Position(door.x, door.y))) {
                field[door.y][door.x] = CellTypes.DOOR;
            }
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
        player.setDirection(direction);
        player.move();
    }

    public void moveCreatures() {
        for (Enemy enemy : enemies) {
            enemy.move();
        }
    }

    //если player не на клатке road то он по любому в комнате
    public void discoverCells(Player player) {
        int x = player.getPosition().x();
        int y = player.getPosition().y();
        //getclosecells = visibillty.See;
        int roomkey = -1;
        if (getField()[y][x] != CellTypes.ROAD) {
            roomkey = Utillity.getZone(x, y);
        }
        if (roomkey != -1) {
            Room room = rooms.get(roomkey);
            int rx = room.getX();
            int ry = room.getY();
            //for (rx, rx < room.getWidth(), ++) {
            //    for (ry, ry < room.getWidth(), ++) {
            //        seeField[y][x] = Visibillty.SEE;
            //    }
            //}
        }
    }

    public void updateSeeField() {
        //updateDiscoveredCells();
        discoverCells(player);//тут и ближни клетки и клетки комнаты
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
