package s21.domain.map;

import java.util.*;

public class CurrentMap {
    private final Map<Integer, Room> rooms = new HashMap<>();
    private final Set<Integer> connections = new HashSet<>();
    private final List<List<int[]>> corridors = new ArrayList<>();
    private int startRoomId;
    private int endRoomId;

    public int getStartRoomId() {
        return startRoomId;
    }

    public int getEndRoomId() {
        return endRoomId;
    }

    public void generateStartEndRoom() {
        if (rooms.isEmpty()) return;
        List<Integer> ids = new ArrayList<>(rooms.keySet());
        startRoomId = ids.get(Utillity.random(0, ids.size() - 1));
        do {
            endRoomId = ids.get(Utillity.random(0, ids.size() - 1));
        } while (endRoomId == startRoomId);
        //Field.markStartEndRooms(rooms.get(startRoomId), rooms.get(endRoomId));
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

    public List<List<int[]>> getCorridors() {
        return corridors;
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
                room.generateDoors(allowedSides);
                rooms.put(roomId++, room);
                Field.addRoomToField(room);
            }
        }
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

    // тут же тоже надо опредлять fromdoor откуда и мб давать в carvecorridor
    public void generateRoads() {
        for (int key = 0; key < rooms.size(); key++) {
            Room room = rooms.get(key);
            for (Door fromDoor : room.doors) {
                Map.Entry<Integer, Door> target = findTargetDoor(key, fromDoor);
                if (target == null) continue;
                Door neighborDoor = target.getValue();
                carveCorridorBetween(fromDoor, neighborDoor);
            }
        }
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



    private Map.Entry<Integer, Door> findTargetDoor(int roomKey, Door fromDoor) {
        boolean fromIsHorizontal = (fromDoor.getSide() == Sides.LEFT || fromDoor.getSide() == Sides.RIGHT);
        int bestNeighbor = -1;
        Door bestDoor = null;
        int bestDist = Integer.MAX_VALUE;
        List<Integer> neighbors = getNeighbors(roomKey);
        for (int neighborKey : neighbors) {
            if (checkConnection(roomKey, neighborKey)) continue;

            Room neighborRoom = rooms.get(neighborKey);

            Door nearestSameOrient = null;
            int nearestDist = Integer.MAX_VALUE;

            for (Door d : neighborRoom.doors) {
                boolean dIsHorizontal = (d.getSide() == Sides.LEFT || d.getSide() == Sides.RIGHT);
                if (dIsHorizontal != fromIsHorizontal) continue; // не той ориентации — пропускаем

                int dist = Utillity.manhattan(fromDoor.x, fromDoor.y, d.x, d.y);
                if (dist < nearestDist) {
                    nearestDist = dist;
                    nearestSameOrient = d;
                }
            }

            // если у этого соседа нет двери нужной ориентации — пропускаем его
            if (nearestSameOrient == null) continue;

            // иначе рассматриваем найденную ориентированную дверь как кандидат
            if (nearestDist < bestDist) {
                bestDist = nearestDist;
                bestNeighbor = neighborKey;
                bestDoor = nearestSameOrient;
            }
        }

        if (bestNeighbor == -1) return null;
        return new AbstractMap.SimpleEntry<>(bestNeighbor, bestDoor);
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

    private void addConnection(int a, int b) {
        connections.add(uniqueKey(a, b));
    }

    public Map<Integer, Room> getRooms() {
        return rooms;
    }
}
