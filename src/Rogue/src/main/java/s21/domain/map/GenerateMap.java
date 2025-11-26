package s21.domain.map;

import s21.domain.entity.Enemy;
import s21.domain.entity.Items.Food;
import s21.domain.entity.Items.Potion;
import s21.domain.entity.Items.Scroll;
import s21.domain.entity.Items.Weapon;
import s21.domain.entity.Player;
import s21.domain.entity.Position;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Utillity;

import java.util.*;

public class GenerateMap {
    Field currentField;

    public GenerateMap(Field currentField) {
        this.currentField = currentField;
    }

    public void generateMap() {
        generateAll();
        currentField.updateField();
        generateStairs();
        currentField.initSeeField();
    }

    public void generateAll() {
        generateRooms();
        generateStartEndRoom();
        generateRoads();
        generateEnemies();
        startPlayerPosition();
        generateWeapons();
        generatePotions();
        generateFood();
        generateScrolls();
    }

    public void generateRooms() {
        currentField.initField();
        int roomId = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int zoneX = col * Utillity.ZONE_WIDTH;
                int zoneY = row * Utillity.ZONE_HEIGHT;
                Room room = new Room();
                room.generateRoom(zoneX, zoneY, Utillity.ZONE_WIDTH, Utillity.ZONE_HEIGHT);
                Set<Sides> allowedSides = Utillity.getAllowedDoorSides(roomId);
                room.generateDoors(allowedSides, Utillity.isCornerRoom(roomId));
                currentField.getRooms().put(roomId++, room);
                currentField.addRoomToField(room);
            }
        }
    }

    public void generateRoads() {
        for (Map.Entry<Integer, Room> entry : currentField.getRooms().entrySet()) {
            int roomKey = entry.getKey();
            Room room = entry.getValue();
            for (Door fromDoor : room.getDoors()) {
                Map.Entry<Integer, Door> target = findTargetDoor(roomKey, fromDoor, true);
                if (target != null) {
                    int neighborKey = target.getKey();
                    Door toDoor = target.getValue();
                    boolean facing = Utillity.areDoorsFacingEachOther(fromDoor, toDoor);
                    if (facing && Utillity.treatAsComplexEvenIfFacing(roomKey, neighborKey, fromDoor)) {
                        facing = false;
                    }
                    carveCorridorPath(fromDoor, toDoor, facing);
                }
            }
        }

        for (Map.Entry<Integer, Room> entry : currentField.getRooms().entrySet()) {
            int roomKey = entry.getKey();
            Room room = entry.getValue();
            for (Door fromDoor : room.getDoors()) {
                Map.Entry<Integer, Door> target = findTargetDoor(roomKey, fromDoor, false);
                if (target != null) {
                    Door toDoor = target.getValue();
                    carveCorridorPath(fromDoor, toDoor, false);
                }
            }
        }

        for (Map.Entry<Integer, Room> entry : currentField.getRooms().entrySet()) {
            Room room = entry.getValue();
            for (Door fromDoor : room.getDoors()) {
                if (fromDoor.getStatus() != Door.Status.CONNECTED) {
                    connectDoorToNearestCorridor(fromDoor);
                }
            }
        }
    }

    private Map.Entry<Integer, Door> findTargetDoor(int roomKey, Door fromDoor, boolean onlyFacing) {
        if (fromDoor.getStatus() == Door.Status.CONNECTED) {
            return null;
        }

        for (int neighborKey : Utillity.getNeighbors(roomKey)) {
            if (checkConnection(roomKey, neighborKey)) continue;
            Room neighbor = currentField.getRooms().get(neighborKey);
            if (neighbor == null) continue;
            for (Door toDoor : neighbor.getDoors()) {
                if (toDoor.getStatus() == Door.Status.CONNECTED) continue;

                if (onlyFacing) {
                    if (Utillity.areDoorsFacingEachOther(fromDoor, toDoor)) {
                        addConnection(roomKey, neighborKey);
                        fromDoor.setStatus(Door.Status.CONNECTED);
                        toDoor.setStatus(Door.Status.CONNECTED);
                        return new AbstractMap.SimpleEntry<>(neighborKey, toDoor);
                    }
                } else {
                    addConnection(roomKey, neighborKey);
                    fromDoor.setStatus(Door.Status.CONNECTED);
                    toDoor.setStatus(Door.Status.CONNECTED);
                    return new AbstractMap.SimpleEntry<>(neighborKey, toDoor);
                }
            }
        }
        return null;
    }

    private int uniqueKey(int a, int b) {
        return Math.min(a, b) * 100 + Math.max(a, b);
    }

    private boolean checkConnection(int a, int b) {
        return currentField.getConnections().contains(uniqueKey(a, b));
    }

    private void carveCorridorPath(Door fromDoor, Door toDoor, boolean facing) {
        List<int[]> path = new ArrayList<>();
        int[] start = Utillity.offsetBySide(fromDoor);
        int[] end = Utillity.offsetBySide(toDoor);
        int cx = start[0];
        int cy = start[1];
        int endX = end[0];
        int endY = end[1];

        path.add(new int[]{cx, cy});

        if (facing) {
            while (cx != endX) {
                cx += (endX > cx) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
            while (cy != endY) {
                cy += (endY > cy) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
        } else {
            int roomA = Utillity.findRoomByDoor(fromDoor.x, fromDoor.y, currentField);
            int roomB = Utillity.findRoomByDoor(toDoor.x, toDoor.y, currentField);
            boolean vertical = Utillity.isVertical(roomA, roomB);
            boolean reverseOrder = (fromDoor.getSide() == toDoor.getSide());
            move(path, cx, cy, endX, endY, vertical ? !reverseOrder : reverseOrder);
            int[] last = path.get(path.size() - 1);
            int lx = last[0], ly = last[1];
            if (lx != endX) {
                int[] r = moveAxis(path, lx, ly, endX, endY, true);
                lx = r[0]; ly = r[1];
            }
            if (ly != endY) {
                int[] r = moveAxis(path, lx, ly, endX, endY, false);
                lx = r[0]; ly = r[1];
            }
        }

        currentField.getCorridors().add(path);
        currentField.addCorridorToField(path);

        int ra = Utillity.findRoomByDoor(fromDoor.x, fromDoor.y, currentField);
        int rb = Utillity.findRoomByDoor(toDoor.x, toDoor.y, currentField);
        if (ra != -1 && rb != -1) addConnection(ra, rb);
    }

    public void connectDoorToNearestCorridor(Door door) {
        if (door == null || door.getStatus() == Door.Status.CONNECTED) return;
        if (currentField.getCorridors().isEmpty()) {
            System.out.printf("No existing corridors to attach to door (%d,%d)%n", door.x, door.y);
            return;
        }
        int doorCol = Math.max(0, Math.min(Utillity.GAME_WIDTH - 1, door.x)) / Utillity.ZONE_WIDTH;
        int doorRow = Math.max(0, Math.min(Utillity.GAME_HEIGHT - 1, door.y)) / Utillity.ZONE_HEIGHT;
        int doorZone = doorRow * 3 + doorCol;
        int[] start = Utillity.offsetBySide(door);
        int sx = start[0];
        int sy = start[1];
        List<int[]> candidates = new ArrayList<>();
        for (List<int[]> corridor : currentField.getCorridors()) {
            for (int[] p : corridor) {
                int px = p[0], py = p[1];
                int col = Math.max(0, Math.min(Utillity.GAME_WIDTH - 1, px)) / Utillity.ZONE_WIDTH;
                int row = Math.max(0, Math.min(Utillity.GAME_HEIGHT - 1, py)) / Utillity.ZONE_HEIGHT;
                int zone = row * 3 + col;
                if (zone != doorZone) candidates.add(new int[]{px, py});
            }
        }
        if (candidates.isEmpty()) {
            for (List<int[]> corridor : currentField.getCorridors()) {
                for (int[] p : corridor) candidates.add(new int[]{p[0], p[1]});
            }
        }
        int bestDist = Integer.MAX_VALUE;
        int bestX = -1, bestY = -1;
        for (int[] p : candidates) {
            int dist = Utillity.manhattan(sx, sy, p[0], p[1]);
            if (dist < bestDist) {
                bestDist = dist;
                bestX = p[0];
                bestY = p[1];
            }
        }
        List<int[]> path = new ArrayList<>();
        path.add(new int[]{sx, sy});
        move(path, sx, sy, bestX, bestY, true);
        int[] last = path.get(path.size() - 1);
        int cx = last[0], cy = last[1];
        if (cx != bestX) {
            int[] r = moveAxis(path, cx, cy, bestX, bestY, true);
            cx = r[0]; cy = r[1];
        }
        if (cy != bestY) {
            int[] r = moveAxis(path, cx, cy, bestX, bestY, false);
            cx = r[0]; cy = r[1];
        }
        door.setStatus(Door.Status.CONNECTED);
        currentField.getCorridors().add(path);
        currentField.addCorridorToField(path);
    }

    private void move(List<int[]> path, int cx, int cy, int endX, int endY, boolean sameDir) {
        // исправлено условие цикла: выполняем пока хотя бы одна координата не достигнута
        int safety = 0;
        while (cx != endX || cy != endY) {
            int[] pos;
            if (sameDir) {
                if (cx != endX) {
                    pos = moveAxis(path, cx, cy, endX, endY, true);
                    cx = pos[0]; cy = pos[1];
                }
                if (cy != endY) {
                    pos = moveAxis(path, cx, cy, endX, endY, false);
                    cx = pos[0]; cy = pos[1];
                }
            } else {
                if (cy != endY) {
                    pos = moveAxis(path, cx, cy, endX, endY, false);
                    cx = pos[0]; cy = pos[1];
                }
                if (cx != endX) {
                    pos = moveAxis(path, cx, cy, endX, endY, true);
                    cx = pos[0]; cy = pos[1];
                }
            }

            if (++safety > 5000) {
                System.out.println("move: safety break to avoid infinite loop");
                break;
            }
        }
    }

    private int[] moveAxis(List<int[]> path, int cx, int cy, int endX, int endY, boolean axisX) {
        while (true) {
            if (axisX) { if (cx == endX) break; }
            else { if (cy == endY) break; }
            int step = axisX ? ((endX > cx) ? 1 : -1) : ((endY > cy) ? 1 : -1);
            int nextX = axisX ? cx + step : cx;
            int nextY = axisX ? cy : cy + step;
            if (!Utillity.checkStep(nextX, nextY, currentField)) {
                int altStep = axisX ? ((endY > cy) ? 1 : -1) : ((endX > cx) ? 1 : -1);
                while (Utillity.isRoomNear(cx, cy, currentField)) {
                    if (axisX) {
                        cy += altStep;
                    } else {
                        cx += altStep;
                    }
                    path.add(new int[]{cx, cy});
                }
            } else {
                if (axisX) cx += step;
                else cy += step;
                path.add(new int[]{cx, cy});
            }
        }

        return new int[]{cx, cy};
    }

    public void startPlayerPosition() {
        for (Room room : currentField.getRooms().values()) {
            if (room.getStartRoom()) {
                int startX = room.getX() + room.getWidth() / 2;
                int startY = room.getY() + room.getHeight() / 2;
                if (currentField.getPlayer() == null) {
                    Player newPlayer = new Player(Utillity.PLAYER_START_HEALTH, Utillity.PLAYER_START_MAX_HEALTH,
                            Utillity.PLAYER_START_POWER, Utillity.PLAYER_START_AGILITY, new Position(startX, startY), currentField);
                    currentField.setPlayer(newPlayer);
                } else {
                    Position pos = new Position(startX, startY);
                    currentField.getPlayer().setPosition(pos);
                }
            }
        }
    }

    public void generateStairs() {
        for (Room room : currentField.getRooms().values()) {
            if (room.getEndRoom()) {
                int posX = room.getX() + room.getWidth() / 2;
                int posY = room.getY() + room.getHeight() / 2;
                if (Utillity.inRange(new Position(posX, posY))) {
                    currentField.getField()[posY][posX] = CellTypes.NEXT_LEVEL;
                }
            }
        }
    }

    public void generateEnemies() {
        int minEnemies = Utillity.MIN_ENEMIES + (currentField.getLevel() - 1) * Utillity.LEVEL_INCREASE;
        int maxEnemies = (int) (minEnemies + minEnemies * 0.5);
        int countEnemies = Utillity.random(minEnemies, maxEnemies);
        int MAX_ENEMIES_PER_ROOM = 3;
        Map<Room, Integer> roomEnemyCount = new LinkedHashMap<>();
        for (Room room : currentField.getRooms().values()) {
            if (!room.getStartRoom()) {
                roomEnemyCount.put(room, 0);
            }
        }
        List<Room> roomPool = new ArrayList<>(roomEnemyCount.keySet());
        Collections.shuffle(roomPool);
        for (int i = 0; i < countEnemies && !roomPool.isEmpty(); i++) {
            Room room = roomPool.get(Utillity.random(0, roomPool.size() - 1));
            List<Position> freeCells = collectFreeCellsInRoom(room);
            if (freeCells.isEmpty()) {
                roomPool.remove(room);
                continue;
            }
            Position spawnPos = pickRandomFreeCell(freeCells);
            Enemy.EnemyType type = Enemy.EnemyType.values()[Utillity.random(0, Enemy.EnemyType.values().length - 1)];
            int lvl = Math.max(1, currentField.getLevel());
            int[] stats = generateEnemyStats(type, lvl);
            int health = stats[0];
            int power = stats[1];
            int agility = stats[2];
            int hostility = stats[3];
            Enemy enemy = new Enemy(type, health, health, power, agility, hostility, spawnPos, currentField);
            currentField.getEnemies().add(enemy);
            int newCount = roomEnemyCount.get(room) + 1;
            roomEnemyCount.put(room, newCount);
            if (newCount >= MAX_ENEMIES_PER_ROOM) {
                roomPool.remove(room);
            }
        }
        currentField.addEnemiesToField();
        System.out.printf("Generated %d enemies across %d rooms (remaining available rooms=%d)%n", countEnemies, currentField.getEnemies().size(), roomPool.size());
    }

    private int[] generateEnemyStats(Enemy.EnemyType type, int level) {
        int health = 0, power = 0, agility = 0, hostility = 0;
        switch (type) {
            case ZOMBIE:
                health = Utillity.ZOMBIE_BASE_HEALTH + level * 3;
                power = Utillity.ZOMBIE_BASE_POWER + level;
                agility = Utillity.ZOMBIE_BASE_AGILITY + level / 2;
                hostility = Utillity.random(2, 4);
                break;
            case VAMPIRE:
                health = Utillity.VAMPIRE_BASE_HEALTH + level * 2;
                power = Utillity.VAMPIRE_BASE_POWER + level;
                agility = Utillity.VAMPIRE_BASE_AGILITY + level;
                hostility = Utillity.random(4, 5);
                break;
            case GHOST:
                health = Utillity.GHOST_BASE_HEALTH + level;
                power = Utillity.GHOST_BASE_POWER + level / 2;
                agility = Utillity.GHOST_BASE_AGILITY + level;
                hostility = Utillity.random(1, 3);
                break;
            case OGRE:
                health = Utillity.OGRE_BASE_HEALTH + level * 4;
                power = Utillity.OGRE_BASE_POWER + level * 2;
                agility = Utillity.OGRE_BASE_AGILITY;
                hostility = Utillity.random(3, 4);
                break;
            case SNAKE:
                health = Utillity.SNAKE_BASE_HEALTH + level;
                power = Utillity.SNAKE_BASE_POWER + level;
                agility = Utillity.SNAKE_BASE_AGILITY + level;
                hostility = Utillity.random(3, 5);
                break;
        }

        return new int[]{health, power, agility, hostility};
    }

    public void generateWeapons() {
        int minWeapons = Utillity.MIN_WEAPONS;
        int maxWeapons = Utillity.MAX_WEAPONS;
        int countWeapons = Utillity.random(minWeapons, maxWeapons);
        int MAX_WEAPONS_PER_ROOM = 1;
        Map<Room, Integer> roomWeaponCount = new LinkedHashMap<>();
        for (Room room : currentField.getRooms().values()) {
            if (!room.getStartRoom()) {
                roomWeaponCount.put(room, 0);
            }
        }
        List<Room> roomPool = new ArrayList<>(roomWeaponCount.keySet());
        Collections.shuffle(roomPool);
        Weapon.WeaponType[] allWeaponTypes = Weapon.WeaponType.values();
        for (int i = 0; i < countWeapons && !roomPool.isEmpty(); i++) {
            Room room = roomPool.get(Utillity.random(0, roomPool.size() - 1));
            List<Position> freeCells = collectFreeCellsInRoom(room);
            if (freeCells.isEmpty()) {
                roomPool.remove(room);
                continue;
            }
            Position spawnPos = pickRandomFreeCell(freeCells);
            int randomIndex = Utillity.random(0, allWeaponTypes.length - 1);
            Weapon.WeaponType randomWeaponType = allWeaponTypes[randomIndex];
            Weapon weapon = new Weapon(randomWeaponType, spawnPos);
            currentField.getWeapons().add(weapon);
            int newCount = roomWeaponCount.get(room) + 1;
            roomWeaponCount.put(room, newCount);
            if (newCount >= MAX_WEAPONS_PER_ROOM) {
                roomPool.remove(room);
            }
        }
        currentField.addWeaponsToField();
    }

    public void generatePotions() {
        int minPotions = Utillity.MIN_POTIONS;
        int maxPotions = Utillity.MAX_POTIONS;
        int count = Utillity.random(minPotions, maxPotions);
        int MAX_POTIONS_PER_ROOM = 2;
        Map<Room, Integer> roomPotionCount = new LinkedHashMap<>();
        for (Room room : currentField.getRooms().values()) {
            if (!room.getStartRoom()) {
                roomPotionCount.put(room, 0);
            }
        }
        List<Room> roomPool = new ArrayList<>(roomPotionCount.keySet());
        Collections.shuffle(roomPool);
        for (int i = 0; i < count && !roomPool.isEmpty(); i++) {
            Room room = roomPool.get(Utillity.random(0, roomPool.size() - 1));
            List<Position> freeCells = collectFreeCellsInRoom(room);
            if (freeCells.isEmpty()) {
                roomPool.remove(room);
                continue;
            }
            Position spawnPos = pickRandomFreeCell(freeCells);
            int baseValue = 2 + currentField.getLevel() / 3;
            int value = Utillity.random(baseValue, baseValue + 3);
            Potion potion = new Potion(value, spawnPos);
            currentField.getPotions().add(potion);
            int newCount = roomPotionCount.get(room) + 1;
            roomPotionCount.put(room, newCount);
            if (newCount >= MAX_POTIONS_PER_ROOM) {
                roomPool.remove(room);
            }
        }
        currentField.addPotionsToField();
    }

    public void generateFood() {
        int minFood = Utillity.MIN_FOOD;
        int maxFood = Utillity.MAX_FOOD;
        int count = Utillity.random(minFood, maxFood);
        int MAX_FOOD_PER_ROOM = 2;
        Map<Room, Integer> roomCount = new LinkedHashMap<>();
        for (Room room : currentField.getRooms().values()) {
            if (!room.getStartRoom()) {
                roomCount.put(room, 0);
            }
        }
        List<Room> roomPool = new ArrayList<>(roomCount.keySet());
        Collections.shuffle(roomPool);
        for (int i = 0; i < count && !roomPool.isEmpty(); i++) {
            Room room = roomPool.get(Utillity.random(0, roomPool.size() - 1));
            List<Position> freeCells = collectFreeCellsInRoom(room);
            if (freeCells.isEmpty()) {
                roomPool.remove(room);
                continue;
            }
            Position spawnPos = pickRandomFreeCell(freeCells);
            int baseValue = 2 + currentField.getLevel() / 3;
            int value = Utillity.random(baseValue, baseValue + 3);
            Food food = new Food(value, spawnPos);
            currentField.getFood().add(food);
            int newCount = roomCount.get(room) + 1;
            roomCount.put(room, newCount);
            if (newCount >= MAX_FOOD_PER_ROOM) {
                roomPool.remove(room);
            }
        }
        currentField.addFoodToField();
    }

    public void generateScrolls() {
        int minScroll = Utillity.MIN_SCROLLS;
        int maxScroll = Utillity.MAX_SCROLLS;
        int count = Utillity.random(minScroll, maxScroll);
        int MAX_SCROLL_PER_ROOM = 1;
        Map<Room, Integer> roomCount = new LinkedHashMap<>();
        for (Room room : currentField.getRooms().values()) {
            if (!room.getStartRoom()) {
                roomCount.put(room, 0);
            }
        }
        List<Room> roomPool = new ArrayList<>(roomCount.keySet());
        Collections.shuffle(roomPool);
        for (int i = 0; i < count && !roomPool.isEmpty(); i++) {
            Room room = roomPool.get(Utillity.random(0, roomPool.size() - 1));
            List<Position> freeCells = collectFreeCellsInRoom(room);
            if (freeCells.isEmpty()) {
                roomPool.remove(room);
                continue;
            }
            Position spawnPos = pickRandomFreeCell(freeCells);
            int baseValue = 2 + currentField.getLevel() / 3;
            int value = Utillity.random(baseValue, baseValue + 3);
            Scroll scroll = new Scroll(value, spawnPos);
            currentField.getScrolls().add(scroll);
            int newCount = roomCount.get(room) + 1;
            roomCount.put(room, newCount);
            if (newCount >= MAX_SCROLL_PER_ROOM) {
                roomPool.remove(room);
            }
        }
        currentField.addScrollsToField();
    }

    public List<Position> collectFreeCellsInRoom(Room room) {
        List<Position> free = new ArrayList<>();
        int x0 = room.getX();
        int y0 = room.getY();
        int x1 = x0 + room.getWidth();
        int y1 = y0 + room.getHeight();
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                if (currentField.getCell(x, y) == CellTypes.ROOM) {
                    free.add(new Position(x, y));
                }
            }
        }
        return free;
    }

    public Position pickRandomFreeCell(List<Position> freeCells) {
        if (freeCells == null || freeCells.isEmpty()) {
            return null;
        }
        int index = Utillity.random(0, freeCells.size() - 1);
        return freeCells.remove(index);
    }

    private void addConnection(int a, int b) {
        currentField.getConnections().add(uniqueKey(a, b));
    }

    public void generateStartEndRoom() {
        List<Integer> ids = new ArrayList<>(currentField.getRooms().keySet());
        int startRoomId = ids.get(Utillity.random(0, ids.size() - 1));
        int endRoomId;
        do {
            endRoomId = ids.get(Utillity.random(0, ids.size() - 1));
        } while (endRoomId == startRoomId);
        Room startRoom = currentField.getRooms().get(startRoomId);
        Room endRoom = currentField.getRooms().get(endRoomId);
        startRoom.setStartRoom(true);
        endRoom.setEndRoom(true);
        System.out.printf("Start room: #%d | End room: #%d%n", startRoomId, endRoomId);
    }
}
