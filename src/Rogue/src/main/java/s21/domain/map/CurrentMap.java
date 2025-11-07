package s21.domain.map;

import java.util.*;

public class CurrentMap {
    private final Map<Integer, Room> rooms = new HashMap<>();
    private final Set<Integer> connections = new HashSet<>();
    private final List<List<int[]>> corridors = new ArrayList<>();

    public void generateRooms() {
        Field.initGame();
        int roomId = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int zoneX = col * Utillity.ZONE_WIDTH;
                int zoneY = row * Utillity.ZONE_HEIGHT;
                Room room = new Room();
                room.generateRoom(zoneX, zoneY, Utillity.ZONE_WIDTH, Utillity.ZONE_HEIGHT);
                Set<Sides> allowedSides = Utillity.getAllowedDoorSides(roomId);
                room.generateDoors(allowedSides, Utillity.isCornerRoom(roomId));
                rooms.put(roomId++, room);
                Field.addRoomToField(room);
            }
        }
    }
    public void generateRoads() {
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            int roomKey = entry.getKey();
            Room room = entry.getValue();
            for (Door fromDoor : room.doors) {
                Map.Entry<Integer, Door> target = findTargetDoor(roomKey, fromDoor, true); // true = искать только facing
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

        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            int roomKey = entry.getKey();
            Room room = entry.getValue();
            for (Door fromDoor : room.doors) {
                Map.Entry<Integer, Door> target = findTargetDoor(roomKey, fromDoor, false); // false = искать любых
                if (target != null) {
                    Door toDoor = target.getValue();
                    carveCorridorPath(fromDoor, toDoor, false);
                }
            }
        }
        // сделать надо чтобы находилась
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            int roomKey = entry.getKey();
            Room room = entry.getValue();
            for (Door fromDoor : room.doors) {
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
            Room neighbor = rooms.get(neighborKey);
            for (Door toDoor : neighbor.doors) {
                if (toDoor.getStatus() == Door.Status.CONNECTED) continue;

                if (onlyFacing) {
                    if (Utillity.areDoorsFacingEachOther(fromDoor, toDoor)) {
                        // Нашли подходящую facing дверь
                        addConnection(roomKey, neighborKey);
                        fromDoor.setStatus(Door.Status.CONNECTED);
                        toDoor.setStatus(Door.Status.CONNECTED);
                        return new AbstractMap.SimpleEntry<>(neighborKey, toDoor);
                    }
                } else {
                    // Ищем любую дверь, не только facing
                    addConnection(roomKey, neighborKey);
                    fromDoor.setStatus(Door.Status.CONNECTED);
                    toDoor.setStatus(Door.Status.CONNECTED);
                    return new AbstractMap.SimpleEntry<>(neighborKey, toDoor);
                }
            }
        }
        return null; // Не найдено подходящей двери
    }
    private int uniqueKey(int a, int b) {
        return Math.min(a, b) * 100 + Math.max(a, b);
    }

    private boolean checkConnection(int a, int b) {
        return connections.contains(uniqueKey(a, b));
    }

    private void carveCorridorPath(Door fromDoor, Door toDoor, boolean facing) {
        List<int[]> path = new ArrayList<>();
        int startX = fromDoor.x;
        int startY = fromDoor.y;
        int endX = toDoor.x;
        int endY = toDoor.y;
        int[] start = Utillity.offsetBySide(fromDoor);
        startX = start[0];
        startY = start[1];
        int[] end = Utillity.offsetBySide(toDoor);
        endX = end[0];
        endY = end[1];
        int cx = startX;
        int cy = startY;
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
            boolean vertical = Utillity.isVertical(Utillity.findRoomByDoor(fromDoor.x, fromDoor.y, this), Utillity.findRoomByDoor(toDoor.x, toDoor.y, this));
            boolean reverseOrder = (fromDoor.getSide() == toDoor.getSide());
            if (vertical) move(path, cx, cy, endX, endY, !reverseOrder);
            else move(path, cx, cy, endX, endY, reverseOrder);
        }
        corridors.add(path);
        Field.addCorridor(path);
        addConnection(Utillity.findRoomByDoor(fromDoor.x, fromDoor.y, this), Utillity.findRoomByDoor(toDoor.x, toDoor.y, this));
        System.out.printf("Corridor built: %d,%d → %d,%d | steps=%d | facing=%b%n",
                fromDoor.x, fromDoor.y, toDoor.x, toDoor.y, path.size(), facing);
    }

    // комментарии не забудь рештиь
    public void connectDoorToNearestCorridor(Door door) {
        int[] start = Utillity.offsetBySide(door);
        int sx = start[0];
        int sy = start[1];

        int bestDist = Integer.MAX_VALUE;
        int bestX = -1, bestY = -1;

        // ищем ближайшую точку коридора
        for (List<int[]> corridor : corridors) {
            for (int[] p : corridor) {
                int dist = Utillity.manhattan(sx, sy, p[0], p[1]);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestX = p[0];
                    bestY = p[1];
                }
            }
        }

        if (bestX == -1) {
            System.out.printf("No existing corridor found to connect door at (%d, %d)%n", door.x, door.y);
            return; // Не удалось соединить
        }

        List<int[]> path = new ArrayList<>();
        path.add(new int[]{sx, sy});

        int cx = sx;
        int cy = sy;

        // Простой L-образный путь: сначала X, потом Y
        while (cx != bestX) {
            cx += (bestX > cx) ? 1 : -1;
            path.add(new int[]{cx, cy});
        }
        while (cy != bestY) {
            cy += (bestY > cy) ? 1 : -1;
            path.add(new int[]{cx, cy});
        }

        door.setStatus(Door.Status.CONNECTED);
        corridors.add(path);
        Field.addCorridor(path);

        System.out.printf(
                "Attached door %d,%d → nearest corridor point %d,%d | steps=%d%n",
                door.x, door.y, bestX, bestY, path.size()
        );
    }


    private void move(List<int[]> path, int cx, int cy, int endX, int endY, boolean sameDir) {
        while (cx != endX && cy != endY) {
            int[] pos;
            if (sameDir) {
                pos = moveAxis(path, cx, cy, endX, endY, true);
                cx = pos[0];
                cy = pos[1];
                pos = moveAxis(path, cx, cy, endX, endY, false);
                cx = pos[0];
                cy = pos[1];
            } else {
                pos = moveAxis(path, cx, cy, endX, endY, false);
                cx = pos[0];
                cy = pos[1];
                pos = moveAxis(path, cx, cy, endX, endY, true);
                cx = pos[0];
                cy = pos[1];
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
            if (!Utillity.checkStep(nextX, nextY)) {
                int altStep = axisX ? ((endY > cy) ? 1 : -1) : ((endX > cx) ? 1 : -1);
                while (Utillity.isRoomNear(cx, cy)) {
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

    private void generatePerson() {
        CellTypes[][] field = Field.getField();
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
    // потом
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

    public int getStartRoomId() {
        return startRoomId;
    }

    public int getEndRoomId() {
        return endRoomId;
    }
}
