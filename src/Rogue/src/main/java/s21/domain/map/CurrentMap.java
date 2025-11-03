package s21.domain.map;

import java.util.*;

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

            Map.Entry<Integer, Map.Entry<Door, Door>> target = findTargetDoor(roomKey, room);
            if (target == null) continue;

            int neighborKey = target.getKey();
            Door fromDoor = target.getValue().getKey();
            Door toDoor = target.getValue().getValue();

            carveCorridorBetween(fromDoor, toDoor);

            System.out.printf(
                    "Corridor from room %d (%s) → room %d (%s)%n",
                    roomKey, fromDoor.getSide(), neighborKey, toDoor.getSide()
            );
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

        // выход из комнаты (отступ на 1 клетку наружу)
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

        path.add(new int[]{startX, startY});

        // 🔥 Теперь логика обхода
        // Определяем направление комнат
        boolean sameRow = (fromRoom.y == toRoom.y);
        boolean sameCol = (fromRoom.x == toRoom.x);

        if (sameRow) {
            // комнаты расположены горизонтально
            int midY;
            // обходим сверху или снизу — выбираем свободную сторону
            if (startY > fromRoom.y + fromRoom.height / 2) {
                // идём под комнатами
                midY = Math.max(fromRoom.y + fromRoom.height, toRoom.y + toRoom.height) + 1;
            } else {
                // идём над комнатами
                midY = Math.min(fromRoom.y, toRoom.y) - 1;
            }

            // шаг 1 — горизонтально от первой двери
            while (startX != endX) {
                startX += (endX > startX) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

            // шаг 2 — вверх или вниз до обходной линии
            while (startY != midY) {
                startY += (midY > startY) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

            // шаг 3 — горизонтально к целевой двери
            while (startX != endX) {
                startX += (endX > startX) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

            // шаг 4 — поднимаемся или опускаемся к двери
            while (startY != endY) {
                startY += (endY > startY) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

        } else if (sameCol) {
            // комнаты вертикально друг над другом
            int midX;
            if (startX > fromRoom.x + fromRoom.width / 2) {
                // обходим справа
                midX = Math.max(fromRoom.x + fromRoom.width, toRoom.x + toRoom.width) + 1;
            } else {
                // обходим слева
                midX = Math.min(fromRoom.x, toRoom.x) - 1;
            }

            while (startY != endY) {
                startY += (endY > startY) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

            while (startX != midX) {
                startX += (midX > startX) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

            while (startY != endY) {
                startY += (endY > startY) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }

            while (startX != endX) {
                startX += (endX > startX) ? 1 : -1;
                path.add(new int[]{startX, startY});
            }
        }

        // Сохраняем и рисуем
        corridors.add(path);
        Field.addCorridor(path);

        int roomA = findRoomByDoor(fromDoor.x, fromDoor.y);
        int roomB = findRoomByDoor(toDoor.x, toDoor.y);
        if (roomA != -1 && roomB != -1) addConnection(roomA, roomB);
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
