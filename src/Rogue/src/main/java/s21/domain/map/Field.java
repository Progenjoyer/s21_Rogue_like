package s21.domain.map;

import s21.domain.entity.Player;
import java.util.*;

public class Field {
    private final CellTypes[][] field = new CellTypes[Utillity.GAME_HEIGHT][Utillity.GAME_WIDTH];
    private final Map<Integer, Room> rooms = new HashMap<>();
    private final Set<Integer> connections = new HashSet<>();
    private final List<List<int[]>> corridors = new ArrayList<>();
    private Player player;

    public void initGame() {
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                field[y][x] = CellTypes.EMPTY;
            }
        }
    }

    public void addRoomToField(Room room) {
        for (int y = room.getY(); y < room.getY() + room.getHeight(); y++) {
            for (int x = room.getX(); x < room.getX() + room.getWidth(); x++) {
                field[y][x] = CellTypes.ROOM;
            }
        }
        for (Door door : room.getDoors()) {
            field[door.y][door.x] = CellTypes.DOOR;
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

    public void startPlayerPosition() {
        for (Room room : rooms.values()) {
            if (room.getStartRoom()) {
                int startX = room.getX() + room.getWidth() / 2;
                int startY = room.getY() + room.getHeight() / 2;
                if (player == null) {
                    //player = new Player();
                } else {
                    //player.setPosition();
                }
            }
        }

    }
    public CellTypes[][] getField() {
        return field;
    }
    public Map<Integer, Room> getRooms() {
        return rooms;
    }
    public List<List<int[]>> getCorridors() {
        return corridors;
    }
    public Set<Integer> getConnections() { return connections; }
    public CellTypes getCell(int x, int y) { return field[y][x];}
}
