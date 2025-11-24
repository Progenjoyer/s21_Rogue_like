package s21.domain.utill;

import s21.domain.entity.Position;
import s21.domain.map.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Utillity {
    public static final int GAME_WIDTH = 90;
    public static final int GAME_HEIGHT = 42;
    public static final int ZONE_WIDTH = GAME_WIDTH / 3;
    public static final int ZONE_HEIGHT = GAME_HEIGHT / 3;
    public static final int MIN_ROOM_WIDTH = 5;
    public static final int MIN_ROOM_HEIGHT = 5;
    public static final int MAX_ROOM_WIDTH = ZONE_WIDTH - 5;
    public static final int MAX_ROOM_HEIGHT = ZONE_HEIGHT - 5;
    public static final int MIN_DOOR_NUMBERS = 1;
    public static final int MAX_DOOR_NUMBERS = 3;
    public static final int MIN_ENEMIES = 3;
    public static final int LEVEL_INCREASE = 2;
    public static final int MIN_WEAPONS = 0;
    public static final int MAX_WEAPONS = 3;
    public static final int MIN_POTIONS = 1;
    public static final int MAX_POTIONS = 5;
    public static final int MIN_SCROLLS = 0;
    public static final int MAX_SCROLLS = 3;
    public static final int MIN_FOOD = 1;
    public static final int MAX_FOOD = 5;
    public static final int LOW_HOSTILITY = 2;
    public static final int MEDIUM_HOSTILITY = 3;
    public static final int HIGH_HOSTILITY = 5;
    public static final int SUPER_HOSTILITY = 7;

    public static int random(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static int manhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public static int getZone(int x, int y) {
        int col = Math.min(x / ZONE_WIDTH, 2);
        int row = Math.min(y / ZONE_HEIGHT, 2);
        return row * 3 + col;
    }

    public static CellTypes[][] copyField(CellTypes[][] field) {
        CellTypes[][] copy = new CellTypes[field.length][];
        for (int i = 0; i < field.length; i++) {
            if (field[i] != null) {
                copy[i] = field[i].clone();
            } else {
                copy[i] = null;
            }
        }
        return copy;
    }

    public static boolean inRange(Position position) {
        if (position == null) {
            return false;
        }
        return position.x() >= 0 && position.x() < Utillity.GAME_WIDTH &&
                position.y() >= 0 && position.y() < Utillity.GAME_HEIGHT;
    }

    public static boolean canMove(Position position, Field field) {
        if (!inRange(position)) {
            return false;
        }
        CellTypes cellType = field.getCell(position.x(), position.y());
        return cellType == CellTypes.DOOR ||
                cellType == CellTypes.ROAD ||
                cellType == CellTypes.ROOM ||
                cellType == CellTypes.NEXT_LEVEL ||
                field.isItemCell(position.x(), position.y());
    }

    public static boolean isCornerRoom(int roomId) {
        return switch (roomId) {
            case 0, 2, 6, 8 -> true;
            default -> false;
        };
    }

    public static int findRoomByDoor(int x, int y, Field currentField) {
        Map<Integer, Room> rooms = currentField.getRooms();
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            for (Door d : entry.getValue().getDoors()) {
                if (d.x == x && d.y == y) return entry.getKey();
            }
            public static List<Position> neighborsCell (Position p,boolean allowDiagonal){
                List<Position> list = new ArrayList<>(allowDiagonal ? 8 : 4);
                list.add(p.up());
                list.add(p.down());
                list.add(p.left());
                list.add(p.right());
                if (allowDiagonal) {
                    list.add(new Position(p.x() - 1, p.y() - 1));
                    list.add(new Position(p.x() + 1, p.y() - 1));
                    list.add(new Position(p.x() - 1, p.y() + 1));
                    list.add(new Position(p.x() + 1, p.y() + 1));
                }
        return list;
            }

            public static Direction getRandomDirection (Position pos, Field field,boolean allowDiagonal){
                List<Position> neigh = Utillity.neighborsCell(pos, allowDiagonal);
                List<Direction> possible = new ArrayList<>(8);
                for (Position p : neigh) {
                    if (!Utillity.canMove(p, field)) continue;
                    int dx = p.x() - pos.x();
                    int dy = p.y() - pos.y();
                    if (dx == 0 && dy == -1) possible.add(Direction.UP);
                    else if (dx == 0 && dy == 1) possible.add(Direction.DOWN);
                    else if (dx == -1 && dy == 0) possible.add(Direction.LEFT);
                    else if (dx == 1 && dy == 0) possible.add(Direction.RIGHT);
                    else if (dx == -1 && dy == -1) possible.add(Direction.UPLEFT);
                    else if (dx == 1 && dy == -1) possible.add(Direction.UPRIGHT);
                    else if (dx == -1 && dy == 1) possible.add(Direction.DOWNLEFT);
                    else if (dx == 1 && dy == 1) possible.add(Direction.DOWNRIGHT);
                }
                if (possible.isEmpty()) return null;
                int idx = Utillity.random(0, possible.size() - 1);
                return possible.get(idx);
            }

            public static boolean canMove (Position position, Field field){
                if (!inRange(position)) {
                    return false;
                }
                CellTypes cellType = field.getCell(position.x(), position.y());
                return switch (cellType) {
                    case ROAD,
                         ROOM,
                         DOOR,
                         NEXT_LEVEL,
                         POTION,
                         FOOD,
                         SCROLL,
                         WEAPON,
                         GOLD -> true;
                    default -> false;
                };
            }

            // FOR Generating Map
            public static boolean isCornerRoom ( int roomId){
                return switch (roomId) {
                    case 0, 2, 6, 8 -> true;
                    default -> false;
                };
            }

            public static int findRoomByDoor ( int x, int y, Field currentField){
                Map<Integer, Room> rooms = currentField.getRooms();
                for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
                    for (Door d : entry.getValue().getDoors()) {
                        if (d.x == x && d.y == y) return entry.getKey();
                    }
                }
                return -1;
            }

            public static boolean areDoorsFacingEachOther (Door a, Door b){
                return switch (a.getSide()) {
                    case LEFT -> b.getSide() == Sides.RIGHT;
                    case RIGHT -> b.getSide() == Sides.LEFT;
                    case TOP -> b.getSide() == Sides.BOTTOM;
                    case BOTTOM -> b.getSide() == Sides.TOP;
                };
            }

            public static Set<Sides> getAllowedDoorSides ( int roomId){
                Set<Sides> allowed = new HashSet<>();
                List<Integer> neigh = getNeighbors(roomId);
                for (int n : neigh) {
                    int delta = n - roomId;
                    switch (delta) {
                        case -1 -> allowed.add(Sides.LEFT);
                        case 1 -> allowed.add(Sides.RIGHT);
                        case -3 -> allowed.add(Sides.TOP);
                        case 3 -> allowed.add(Sides.BOTTOM);
                    }
                }
                return allowed;
            }


            public static List<Integer> getNeighbors ( int key){
                List<Integer> neighbors = new ArrayList<>();
                if (key % 3 != 0) neighbors.add(key - 1); // слева
                if (key % 3 != 2) neighbors.add(key + 1); // справа
                if (key >= 3) neighbors.add(key - 3);     // сверху
                if (key <= 5) neighbors.add(key + 3);     // снизу
                return neighbors;
            }

            public static boolean isVertical ( int roomA, int roomB){
                return Math.abs(roomA - roomB) == 3;
            }

            public static boolean treatAsComplexEvenIfFacing ( int roomKey, int neighborKey, Door fromDoor){
                boolean verticalNeighbors = isVertical(roomKey, neighborKey);
                switch (fromDoor.getSide()) {
                    case LEFT, RIGHT -> {
                        if (verticalNeighbors) return true;
                    }
                    case TOP, BOTTOM -> {
                        if (!verticalNeighbors) return true;
                    }
                }
                return false;
            }

            public static boolean checkStep ( int x, int y, Field currentField){
                try {
                    return currentField.getCell(x, y) != CellTypes.WALL && currentField.getCell(x, y) != CellTypes.DOOR;
                } catch (Exception e) {
                    return false;
                }
            }

            public static boolean isRoomNear ( int x, int y, Field currentField){
                int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] d : dirs) {
                    try {
                        if (currentField.getCell(x + d[0], y + d[1]) == CellTypes.ROOM) return true;
                        if (currentField.getCell(x + d[0], y + d[1]) == CellTypes.DOOR) return true;
                        if (currentField.getCell(x + d[0], y + d[1]) == CellTypes.WALL) return true;
                    } catch (Exception ignored) {
                    }
                }
                return false;
            }

            public static int[] offsetBySide (Door door){
                int dx = 0, dy = 0;
                switch (door.getSide()) {
                    case LEFT -> dx = -1;
                    case RIGHT -> dx = 1;
                    case TOP -> dy = -1;
                    case BOTTOM -> dy = 1;
                }
                return new int[]{door.x + dx, door.y + dy};
            }
        }
    }
}
