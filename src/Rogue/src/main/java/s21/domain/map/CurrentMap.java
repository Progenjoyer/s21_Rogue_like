package s21.domain.map;

import java.util.*;

public class CurrentMap {
    private final Map<Integer, Room> rooms = new HashMap<>();
    private final Set<Integer> connections = new HashSet<>();
    public void generateRooms() {
        Field.initGame();
        int roomId = 0;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int zoneX = col * Utillity.ZONE_WIDTH;
                int zoneY = row * Utillity.ZONE_HEIGHT;
                Room room = new Room();
                room.generateRoom(zoneX, zoneY, Utillity.ZONE_WIDTH, Utillity.ZONE_HEIGHT);
                Set<Door.Side> allowedSides = getAllowedDoorSides(roomId);
                room.generateDoors(allowedSides);
                rooms.put(roomId++, room);
                Field.addRoomToField(room);
            }
        }
    }

    private Set<Door.Side> getAllowedDoorSides(int roomId) {
        Set<Door.Side> allowed = new HashSet<>();
        List<Integer> neigh = getNeighbors(roomId);
        for (int n : neigh) {
            int delta = n - roomId;
            switch (delta) {
                case -1 -> allowed.add(Door.Side.LEFT);
                case 1  -> allowed.add(Door.Side.RIGHT);
                case -3 -> allowed.add(Door.Side.TOP);
                case 3  -> allowed.add(Door.Side.BOTTOM);
            }
        }
        return allowed;
    }

    public void generateRoads() {
        for (int key = 0; key < rooms.size(); key++) {
            Room room = rooms.get(key);
            if (room == null) continue;

            for (Door fromDoor : room.doors) {
                Map.Entry<Integer, Door> target = findTargetDoor(key, fromDoor);
                if (target == null) continue;
                Door neighborDoor = target.getValue();
                carveCorridorBetween(fromDoor.x, fromDoor.y, neighborDoor.x, neighborDoor.y);
            }
        }
    }

    private void carveCorridorBetween(int x1, int y1, int x2, int y2) {
        while()
    }

    private Map.Entry<Integer, Door> findTargetDoor(int roomKey, Door fromDoor) {
        boolean fromIsHorizontal = (fromDoor.side == Door.Side.TOP || fromDoor.side == Door.Side.BOTTOM);
        int bestNeighbor = -1;
        Door bestDoor = null;
        int bestDist = Integer.MAX_VALUE;
        List<Integer> neighbors = getNeighbors(roomKey);
        for (int neighborKey : neighbors) {
            if (checkConnection(roomKey, neighborKey)) continue; // если комнаты уже связаны — пропускаем

            Room neighborRoom = rooms.get(neighborKey);
            if (neighborRoom.doors.isEmpty()) continue;

            Door nearestSameOrient = null;
            int nearestDist = Integer.MAX_VALUE;

            for (Door d : neighborRoom.doors) {
                boolean dIsHorizontal = (d.side == Door.Side.TOP || d.side == Door.Side.BOTTOM);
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
