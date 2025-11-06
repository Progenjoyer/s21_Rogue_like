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
            while (true) {
                Map.Entry<Integer, Map.Entry<Door, Door>> target = findTargetDoor(roomKey, room);
                if (target == null) {
                    target = findTargetDoorSimple(roomKey, room);
                    if (target == null) break;
                }
                int neighborKey = target.getKey();
                Door fromDoor = target.getValue().getKey();
                Door toDoor = target.getValue().getValue();
                boolean facing = Utillity.areDoorsFacingEachOther(fromDoor, toDoor);
                if (facing && Utillity.treatAsComplexEvenIfFacing(roomKey, neighborKey, fromDoor)) {
                    facing = false;
                }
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
        for (int neighborKey : Utillity.getNeighbors(roomKey)) {
            if (checkConnection(roomKey, neighborKey)) continue;
            Room neighbor = rooms.get(neighborKey);
            for (Door fromDoor : room.doors) {
                if (fromDoor.getStatus() == Door.Status.CONNECTED) continue;
                for (Door toDoor : neighbor.doors) {
                    if (toDoor.getStatus() == Door.Status.CONNECTED) continue;
                    if (!Utillity.areDoorsFacingEachOther(fromDoor, toDoor)) continue;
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
        for (int neighborKey : Utillity.getNeighbors(roomKey)) {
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
