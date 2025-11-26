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
    private final Deque<String> messages;
    private Map<Position, Integer> goldAmounts = new HashMap<>();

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
        messages = new ArrayDeque<>();
        level = 1;
    }

    public void updateField() {
        initField();
        for (Room room : getRooms().values()) {
            addRoomToField(room);
        }
        addCorridorsToField();
        addPlayerToField();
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

    public void addPlayerToField() {
        int x = player.getPosition().x();
        int y = player.getPosition().y();
        field[y][x] = CellTypes.PERSON;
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

        } else if (field[position.y()][position.x()] == CellTypes.GOLD) {
            Integer goldAmount = goldAmounts.remove(position);
            if (goldAmount != null) {
                player.getBackpack().addGold(goldAmount);
                field[position.y()][position.x()] = CellTypes.ROOM;
                System.out.println("Подобрано золота: " + goldAmount);
            }
        }
    }

    public void moveCreatures() {
        Iterator<Enemy> iterator = enemies.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();
            Position currentPos = enemy.getPosition();
            field[currentPos.y()][currentPos.x()] = CellTypes.ROOM;
            enemy.move();
            if (!enemy.isAlive()) {
                iterator.remove();
            } else {
                Position newPos = enemy.getPosition();
                field[newPos.y()][newPos.x()] = getEnemyCellType(enemy.getType());
            }
        }
    }

    private CellTypes getEnemyCellType(Enemy.EnemyType type) {
        return switch (type) {
            case ZOMBIE -> CellTypes.ZOMBIE;
            case VAMPIRE -> CellTypes.VAMPIRE;
            case GHOST -> CellTypes.GHOST;
            case OGRE -> CellTypes.OGRE;
            case SNAKE -> CellTypes.SNAKE;
        };
    }

    public void generateGoldFromEnemy(Position position, Enemy.EnemyType type) {
        int goldAmount = calcGoldFromEnemy(type);
        field[position.y()][position.x()] = CellTypes.GOLD;
        goldAmounts.put(position, goldAmount);
    }

    private int calcGoldFromEnemy(Enemy.EnemyType type) {
        int baseGold = switch (type) {
            case ZOMBIE -> 5;
            case VAMPIRE -> 15;
            case GHOST -> 10;
            case OGRE -> 20;
            case SNAKE -> 12;
        };
        int levelBonus = (level - 1) * 2;
        int randomBonus = Utillity.random(0, 5);

        return baseGold + levelBonus + randomBonus;
    }

    public void initSeeField() {
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                seeField[y][x] = CellTypes.HIDE; // Инициализируем всё как скрытое
            }
        }
    }

    public void discoverCells(Player player) {
        if (player == null || player.getPosition() == null) return;
        int px = player.getPosition().x();
        int py = player.getPosition().y();
        List<Position> neighbours = Utillity.neighborsCell(player.getPosition(), true);
        for (Position n : neighbours) {
            if (Utillity.inRange(n)) {
                seeField[n.y()][n.x()] = CellTypes.SEE;
            }
        }
        Room containingRoom = null;
        for (Room room : rooms.values()) {
            int sx = room.getX();
            int sy = room.getY();
            int ex = sx + room.getWidth() - 1;
            int ey = sy + room.getHeight() - 1;
            if (px >= sx && px <= ex && py >= sy && py <= ey) {
                containingRoom = room;
                break;
            }
        }
        if (containingRoom != null) {
            int roomStartX = containingRoom.getX();
            int roomStartY = containingRoom.getY();
            int roomEndX = roomStartX + containingRoom.getWidth() - 1;
            int roomEndY = roomStartY + containingRoom.getHeight() - 1;

            for (int y = roomStartY; y <= roomEndY; y++) {
                for (int x = roomStartX; x <= roomEndX; x++) {
                    Position pos = new Position(x, y);
                    if (Utillity.inRange(pos)) {
                        seeField[y][x] = CellTypes.SEE;
                    }
                }
            }
        }
    }

    public void updateDiscoveredCells() {
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                if (seeField[y][x] == CellTypes.SEE) {
                    seeField[y][x] = CellTypes.DISCOVERED;
                }
            }
        }
    }

    public void updateSeeField() {
        updateDiscoveredCells();
        discoverCells(player);
    }

    public void updateToPrintField() {
        updateSeeField();
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                CellTypes knownStatus = seeField[y][x];
                if (knownStatus == CellTypes.DISCOVERED || knownStatus == CellTypes.SEE) {
                    toPrint[y][x] = field[y][x];
                } else {
                    toPrint[y][x] = knownStatus;
                }
            }
        }
    }

    public void pushMessage(String msg) {
        if (msg == null) return;
        messages.addFirst(msg);
        while (messages.size() > 20) messages.removeLast();
    }

    public List<String> getMessages() { return new ArrayList<>(messages); }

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
    public void setPlayer(Player player) { this.player = player;}

    public void setSeeField(CellTypes[][] seeField) {
        if (seeField == null || seeField.length != Utillity.GAME_HEIGHT) {
            throw new IllegalArgumentException("Invalid seeField dimensions");
        }
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            if (seeField[y] == null || seeField[y].length != Utillity.GAME_WIDTH) {
                throw new IllegalArgumentException("Invalid seeField row dimensions at row " + y);
            }
            System.arraycopy(seeField[y], 0, this.seeField[y], 0, Utillity.GAME_WIDTH);
        }
    }

    public void setToPrint(CellTypes[][] toPrint) {
        if (toPrint == null || toPrint.length != Utillity.GAME_HEIGHT) {
            throw new IllegalArgumentException("Invalid toPrint dimensions");
        }
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            if (toPrint[y] == null || toPrint[y].length != Utillity.GAME_WIDTH) {
                throw new IllegalArgumentException("Invalid toPrint row dimensions at row " + y);
            }
            System.arraycopy(toPrint[y], 0, this.toPrint[y], 0, Utillity.GAME_WIDTH);
        }
    }

    public void setField(CellTypes[][] field) {
        if (field == null || field.length != Utillity.GAME_HEIGHT) {
            throw new IllegalArgumentException("Invalid field dimensions");
        }
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            if (field[y] == null || field[y].length != Utillity.GAME_WIDTH) {
                throw new IllegalArgumentException("Invalid field row dimensions at row " + y);
            }
            System.arraycopy(field[y], 0, this.field[y], 0, Utillity.GAME_WIDTH);
        }
    }

    public int getLevel() {
        return level;
    }
    public void setLevel(int level) {
        this.level = level;
    }
    public void setEnemy(Enemy enemy) {
        this.enemies.add(enemy);
    }
    public CellTypes[][] getField() {
        return field;
    }
    public CellTypes[][] getSeeField() {
        return seeField;
    }
    public CellTypes[][] getToPrintField() {
        return toPrint;
    }
    public Map<Integer, Room> getRooms() {
        return rooms;
    }
    public List<List<int[]>> getCorridors() {
        return corridors;
    }
    public CellTypes[][] getPrintField() {
        updateToPrintField();
        return toPrint;
    }
    public Set<Integer> getConnections() { return connections; }
    public CellTypes getCell(int x, int y) { return field[y][x];}
    public ArrayList<Enemy> getEnemies() { return enemies;}
    public ArrayList<Weapon> getWeapons() { return weapons;}
    public ArrayList<Food> getFood() { return food;}
    public ArrayList<Scroll> getScrolls() { return scrolls;}
    public ArrayList<Potion> getPotions() { return potions;}
}
