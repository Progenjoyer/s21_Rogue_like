package s21.domain.map;

import java.util.*;
import java.util.Arrays;

public class CurrentMap {
    private final Map<Integer, Room> rooms = new HashMap<>();
    private final Set<Integer> connections = new HashSet<>();
    private final List<List<int[]>> corridors = new ArrayList<>();
    private int startRoomId;
    private int endRoomId;

    public void generateStartEndRoom() {
        if (rooms.isEmpty()) return;
        List<Integer> ids = new ArrayList<>(rooms.keySet());
        startRoomId = ids.get(Utillity.random(0, ids.size() - 1));
        do {
            endRoomId = ids.get(Utillity.random(0, ids.size() - 1));
        } while (endRoomId == startRoomId);
        //Field.markStartEndRooms(rooms.get(startRoomId), rooms.get(endRoomId));
    }

    private boolean areDoorsFacingEachOther(Door a, Door b) {
        return switch (a.getSide()) {
            case LEFT -> b.getSide() == Sides.RIGHT;
            case RIGHT -> b.getSide() == Sides.LEFT;
            case TOP -> b.getSide() == Sides.BOTTOM;
            case BOTTOM -> b.getSide() == Sides.TOP;
        };
    }

    private int findRoomByDoor(int x, int y) {
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            for (Door d : entry.getValue().doors) {
                if (d.x == x && d.y == y) {
                    return entry.getKey();
                }
            }
        }
        return -1;
    }

    public void generateRooms() {
        Field.initGame();
        int roomId = 0;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int zoneX = col * Utillity.ZONE_WIDTH;
                int zoneY = row * Utillity.ZONE_HEIGHT;
                Room room = new Room();
                room.generateRoom(zoneX, zoneY, Utillity.ZONE_WIDTH, Utillity.ZONE_HEIGHT);
                Set<Sides> allowedSides = getAllowedDoorSides(roomId);
                room.generateDoors(allowedSides, isCornerRoom(roomId));
                rooms.put(roomId++, room);
                Field.addRoomToField(room);
            }
        }
    }

    private boolean isCornerRoom(int roomId) {
        return switch (roomId) {
            case 0, 2, 6, 8 -> true;
            default -> false;
        };
    }

    private Set<Sides> getAllowedDoorSides(int roomId) {
        Set<Sides> allowed = new HashSet<>();
        List<Integer> neigh = getNeighbors(roomId);
        for (int n : neigh) {
            int delta = n - roomId;
            switch (delta) {
                case -1 -> allowed.add(Sides.LEFT);
                case 1  -> allowed.add(Sides.RIGHT);
                case -3 -> allowed.add(Sides.TOP);
                case 3  -> allowed.add(Sides.BOTTOM);
            }
        }
        return allowed;
    }

    public void generateRoads() {
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            int roomKey = entry.getKey();
            Room room = entry.getValue();

            while (true) {
                Map.Entry<Integer, Map.Entry<Door, Door>> target = findTargetDoor(roomKey, room);

                if (target == null) {
                    target = findTargetDoorSimple(roomKey, room);
                    if (target == null) break; // ✅ выхода нет -> следующая комната
                }

                int neighborKey = target.getKey();
                Door fromDoor = target.getValue().getKey();
                Door toDoor = target.getValue().getValue();

                carveCorridorSmart(fromDoor, toDoor, room, rooms.get(neighborKey));

                System.out.printf(
                        "Corridor from room %d (%s) → room %d (%s)%n",
                        roomKey, fromDoor.getSide(), neighborKey, toDoor.getSide()
                );
            }
        }
    }



    private Map.Entry<Integer, Map.Entry<Door, Door>> findTargetDoor(int roomKey, Room room) {
        int bestNeighbor = -1;
        Door bestFrom = null;
        Door bestTo = null;
        int bestDist = Integer.MAX_VALUE;
        for (int neighborKey : getNeighbors(roomKey)) {
            if (checkConnection(roomKey, neighborKey)) continue;
            Room neighbor = rooms.get(neighborKey);
            for (Door fromDoor : room.doors) {
                if (fromDoor.getStatus() == Door.Status.CONNECTED) continue;
                for (Door toDoor : neighbor.doors) {
                    if (toDoor.getStatus() == Door.Status.CONNECTED) continue;
                    if (!areDoorsFacingEachOther(fromDoor, toDoor)) continue;
                    int dist = Utillity.manhattan(fromDoor.x, fromDoor.y, toDoor.x, toDoor.y);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestNeighbor = neighborKey;
                        bestFrom = fromDoor;
                        bestTo = toDoor;
                    }
                }
            }
        }
        if (bestNeighbor == -1) return null;
        addConnection(roomKey, bestNeighbor);
        bestFrom.setStatus(Door.Status.CONNECTED);
        bestTo.setStatus(Door.Status.CONNECTED);
        return new AbstractMap.SimpleEntry<>(
                bestNeighbor,
                new AbstractMap.SimpleEntry<>(bestFrom, bestTo)
        );
    }

    /**
     * Простая версия: находит первую соседнюю UNUSED дверь и возвращает пару (neighborKey, (fromDoor,toDoor)).
     * Не ищет facing, не выбирает по расстоянию — берёт первую попавшуюся свободную пару.
     */
    private Map.Entry<Integer, Map.Entry<Door, Door>> findTargetDoorSimple(int roomKey, Room room) {
        for (int neighborKey : getNeighbors(roomKey)) {
            if (checkConnection(roomKey, neighborKey)) continue;
            Room neighbor = rooms.get(neighborKey);
            for (Door fromDoor : room.doors) {
                if (fromDoor.getStatus() == Door.Status.CONNECTED) continue;
                for (Door toDoor : neighbor.doors) {
                    if (toDoor.getStatus() == Door.Status.CONNECTED) continue;
                    addConnection(roomKey, neighborKey);
                    fromDoor.setStatus(Door.Status.CONNECTED);
                    toDoor.setStatus(Door.Status.CONNECTED);
                    return new AbstractMap.SimpleEntry<>(
                            neighborKey,
                            new AbstractMap.SimpleEntry<>(fromDoor, toDoor)
                    );
                }
            }
        }
        return null;
    }


    public List<Integer> getNeighbors(int key) {
        List<Integer> neighbors = new ArrayList<>();
        if (key % 3 != 0) neighbors.add(key - 1); // слева
        if (key % 3 != 2) neighbors.add(key + 1); // справа
        if (key >= 3) neighbors.add(key - 3);     // сверху
        if (key <= 5) neighbors.add(key + 3);     // снизу
        return neighbors;
    }

    private int uniqueKey(int a, int b) {
        return Math.min(a, b) * 100 + Math.max(a, b);
    }

    private boolean checkConnection(int a, int b) {
        return connections.contains(uniqueKey(a, b));
    }

    private void carveCorridorBetween(Door fromDoor, Door toDoor) {
        int x1 = fromDoor.x;
        int y1 = fromDoor.y;
        int x2 = toDoor.x;
        int y2 = toDoor.y;
        switch (fromDoor.getSide()) {
            case TOP -> y1 -= 1;
            case BOTTOM -> y1 += 1;
            case LEFT -> x1 -= 1;
            case RIGHT -> x1 += 1;
        }

        switch (toDoor.getSide()) {
            case TOP -> y2 -= 1;
            case BOTTOM -> y2 += 1;
            case LEFT -> x2 -= 1;
            case RIGHT -> x2 += 1;
        }

        List<int[]> path = new ArrayList<>();
        boolean horizontalFirst = Utillity.random(0, 1) == 0;

        int cx = x1;
        int cy = y1;
        path.add(new int[]{cx, cy});

        if (horizontalFirst) {
            while (cx != x2) {
                cx += (x2 > cx) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
            while (cy != y2) {
                cy += (y2 > cy) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
        } else {
            while (cy != y2) {
                cy += (y2 > cy) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
            while (cx != x2) {
                cx += (x2 > cx) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
        }

        // Сохраняем и отрисовываем
        corridors.add(path);
        Field.addCorridor(path);

        int roomA = findRoomByDoor(fromDoor.x, fromDoor.y);
        int roomB = findRoomByDoor(toDoor.x, toDoor.y);
        if (roomA != -1 && roomB != -1) {
            addConnection(roomA, roomB);
        }
    }

    private void carveCorridorSmart(Door fromDoor, Door toDoor, Room fromRoom, Room toRoom) {
        boolean facing = areDoorsFacingEachOther(fromDoor, toDoor);
        System.out.printf("Build corridor %s → %s | facing=%s%n",
                fromDoor.getSide(), toDoor.getSide(), facing);

        if (facing) {
            carveCorridorBetween(fromDoor, toDoor);
        } else {
            carveCorridorAroundRoom(fromDoor, toDoor, fromRoom, toRoom);
        }
    }

    private void carveCorridorAroundRoom(Door fromDoor, Door toDoor, Room fromRoom, Room toRoom) {
        List<int[]> path = new ArrayList<>();

        int startX = fromDoor.x;
        int startY = fromDoor.y;
        int endX = toDoor.x;
        int endY = toDoor.y;

        // Выход из комнаты (отступ на 1 клетку наружу)
        switch (fromDoor.getSide()) {
            case TOP -> startY -= 1;
            case BOTTOM -> startY += 1;
            case LEFT -> startX -= 1;
            case RIGHT -> startX += 1;
        }

        switch (toDoor.getSide()) {
            case TOP -> endY -= 1;
            case BOTTOM -> endY += 1;
            case LEFT -> endX -= 1;
            case RIGHT -> endX += 1;
        }

        // Проверка начальных и конечных координат
        System.out.printf("Initial coordinates: Start(%d, %d), End(%d, %d)%n", startX, startY, endX, endY);

        // Если стартовая и конечная точка одинаковы, сразу завершить
        if (startX == endX && startY == endY) {
            System.out.println("Start and End are the same. No movement needed.");
            return; // Если не нужно двигаться, выходим
        }

        path.add(new int[]{startX, startY}); // Начальная клетка
        System.out.printf("Start: (%d, %d) → End: (%d, %d)%n", startX, startY, endX, endY);  // Отладка

        // Проверим, если комнаты находятся на одной горизонтальной линии
        if (fromRoom.y == toRoom.y) {
            System.out.println("Rooms are on the same horizontal line.");
            // Если комнаты расположены по горизонтали, двигаемся сначала по X
            while (startX != endX) {
                startX += (endX > startX) ? 1 : -1; // Двигаемся вправо или влево
                path.add(new int[]{startX, startY}); // Добавляем каждый шаг
                System.out.printf("Move: (%d, %d) → X-direction%n", startX, startY);  // Отладка
            }

            // Теперь двигаемся по Y
            while (startY != endY) {
                startY += (endY > startY) ? 1 : -1; // Двигаемся вверх или вниз
                path.add(new int[]{startX, startY}); // Добавляем каждый шаг
                System.out.printf("Move: (%d, %d) → Y-direction%n", startX, startY);  // Отладка
            }
        }
        // Если комнаты расположены вертикально, двигаемся по Y сначала
        else if (fromRoom.x == toRoom.x) {
            System.out.println("Rooms are on the same vertical line.");
            while (startY != endY) {
                startY += (endY > startY) ? 1 : -1; // Двигаемся вверх или вниз по Y
                path.add(new int[]{startX, startY}); // Добавляем каждый шаг
                System.out.printf("Move: (%d, %d) → Y-direction%n", startX, startY);  // Отладка
            }

            while (startX != endX) {
                startX += (endX > startX) ? 1 : -1; // Двигаемся вправо или влево по X
                path.add(new int[]{startX, startY}); // Добавляем каждый шаг
                System.out.printf("Move: (%d, %d) → X-direction%n", startX, startY);  // Отладка
            }
        }

        // Теперь сохраняем и рисуем коридор
        corridors.add(path);
        // Правильный вывод пути (массивы координат)
        for (int[] coordinates : path) {
            System.out.println("Path: " + Arrays.toString(coordinates));  // Печать каждого шага пути
        }
        Field.addCorridor(path);

        int roomA = findRoomByDoor(fromDoor.x, fromDoor.y);
        int roomB = findRoomByDoor(toDoor.x, toDoor.y);
        if (roomA != -1 && roomB != -1) addConnection(roomA, roomB);

        System.out.println("Corridor built successfully!");
    }


    private void addConnection(int a, int b) {
        connections.add(uniqueKey(a, b));
    }

    public Map<Integer, Room> getRooms() {
        return rooms;
    }

    public List<List<int[]>> getCorridors() {
        return corridors;
    }

    public int getStartRoomId() {
        return startRoomId;
    }

    public int getEndRoomId() {
        return endRoomId;
    }
}
