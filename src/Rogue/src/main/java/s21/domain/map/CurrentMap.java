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

            while (true) {
                Map.Entry<Integer, Map.Entry<Door, Door>> target = findTargetDoor(roomKey, room);

                if (target == null) {
                    target = findTargetDoorSimple(roomKey, room);
                    if (target == null) break;
                }

                int neighborKey = target.getKey();
                Door fromDoor = target.getValue().getKey();
                Door toDoor = target.getValue().getValue();

                boolean facing = areDoorsFacingEachOther(fromDoor, toDoor);
                System.out.printf("Build corridor %s → %s | facing=%s%n",
                        fromDoor.getSide(), toDoor.getSide(), facing);
                carveCorridorPath(fromDoor, toDoor, facing);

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

    private boolean isVertical(int roomA, int roomB) {
        return Math.abs(roomA - roomB) == 3;
    }

    private int uniqueKey(int a, int b) {
        return Math.min(a, b) * 100 + Math.max(a, b);
    }

    private boolean checkConnection(int a, int b) {
        return connections.contains(uniqueKey(a, b));
    }

    private boolean checkStep(int x, int y) {
        try {
            return Field.getCell(x, y) != CellTypes.ROOM; // true = можно идти
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isRoomNear(int x, int y) {
        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        for (int[] d : dirs) {
            try {
                if (Field.getCell(x + d[0], y + d[1]) == CellTypes.ROOM) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    private void carveCorridorPath(Door fromDoor, Door toDoor, boolean facing) {
        List<int[]> path = new ArrayList<>();

        int startX = fromDoor.x;
        int startY = fromDoor.y;
        int endX = toDoor.x;
        int endY = toDoor.y;

        // 🚪 шаг за дверь из первой комнаты
        switch (fromDoor.getSide()) {
            case TOP -> startY -= 1;
            case BOTTOM -> startY += 1;
            case LEFT -> startX -= 1;
            case RIGHT -> startX += 1;
        }

        // 🚪 точка перед входом во вторую комнату
        switch (toDoor.getSide()) {
            case TOP -> endY -= 1;
            case BOTTOM -> endY += 1;
            case LEFT -> endX -= 1;
            case RIGHT -> endX += 1;
        }

        int cx = startX;
        int cy = startY;
        path.add(new int[]{cx, cy});

        if (facing) {
            // 🟢 Простое соединение — прямая линия
            while (cx != endX) {
                cx += (endX > cx) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
            while (cy != endY) {
                cy += (endY > cy) ? 1 : -1;
                path.add(new int[]{cx, cy});
            }
        } else {
            // 🔵 Сложное соединение — обход комнат
            boolean vertical = isVertical(findRoomByDoor(fromDoor.x, fromDoor.y), findRoomByDoor(toDoor.x, toDoor.y));
            boolean reverseOrder = (fromDoor.getSide() == toDoor.getSide());

            if (vertical) move(path, cx, cy, endX, endY, !reverseOrder);
            else move(path, cx, cy, endX, endY, reverseOrder);
        }

        // Сохраняем и отрисовываем
        corridors.add(path);
        Field.addCorridor(path);

        int roomA = findRoomByDoor(fromDoor.x, fromDoor.y);
        int roomB = findRoomByDoor(toDoor.x, toDoor.y);
        if (roomA != -1 && roomB != -1) addConnection(roomA, roomB);

        System.out.printf("Corridor built: %d,%d → %d,%d | steps=%d | facing=%b%n",
                fromDoor.x, fromDoor.y, toDoor.x, toDoor.y, path.size(), facing);
    }

    private void move(List<int[]> path, int cx, int cy, int endX, int endY, boolean firstX) {
        boolean ignoreNearRoom = true;
        int[] pos = new int[]{cx, cy};

        if (firstX) {
            pos = moveAxis(path, pos, endX, true, ignoreNearRoom);
            pos = moveAxis(path, pos, endY, false, false);
        } else {
            pos = moveAxis(path, pos, endY, false, ignoreNearRoom);
            pos = moveAxis(path, pos, endX, true, false);
        }
    }

    /**
     * Двигается по одной оси, обходя комнаты, при этом обе координаты (cx, cy)
     * хранятся и обновляются внутри массива pos.
     */
    private int[] moveAxis(List<int[]> path, int[] pos, int target, boolean axisX, boolean ignoreNearRoom) {
        int cx = pos[0];
        int cy = pos[1];

        while ((axisX ? cx : cy) != target) {
            int step = (target > (axisX ? cx : cy)) ? 1 : -1;
            int nextX = axisX ? cx + step : cx;
            int nextY = axisX ? cy : cy + step;

            // Пропускаем первую проверку, чтобы не обходить свою комнату
            boolean nearRoom = !ignoreNearRoom && !checkStep(nextX, nextY);

            if (nearRoom) {
                int altStep = (target > (axisX ? cx : cy)) ? 1 : -1;
                while (isRoomNear(cx, cy)) {
                    if (axisX) cy += altStep;
                    else cx += altStep;
                    path.add(new int[]{cx, cy});
                }
            } else {
                if (axisX) cx += step;
                else cy += step;
                path.add(new int[]{cx, cy});
            }

            ignoreNearRoom = false;
        }

        pos[0] = cx;
        pos[1] = cy;
        return pos;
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
