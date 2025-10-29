package s21.domain.map;

import java.util.HashMap;
import java.util.Map;

public class CurrentMap {

    private final Map<Integer, Room> rooms = new HashMap<>();
    private final CellTypes[][] field = new CellTypes[Utillity.GAME_HEIGHT][Utillity.GAME_WIDTH];

    public void initGame() {
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                field[y][x] = CellTypes.EMPTY;
            }
        }
    }
    public void generateRooms() {
        initGame();
        int roomId = 0;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int zoneX = col * Utillity.ZONE_WIDTH;
                int zoneY = row * Utillity.ZONE_HEIGHT;
                Room room = new Room();
                room.generateRoom(zoneX, zoneY, Utillity.ZONE_WIDTH, Utillity.ZONE_HEIGHT);
                room.generateDoors();
                rooms.put(roomId++, room);
                addRoomToField(room);
            }
        }
    }

    private void addRoomToField(Room room) {
        for (int y = room.y; y < room.y + room.height; y++) {
            for (int x = room.x; x < room.x + room.width; x++) {
                field[y][x] = CellTypes.ROOM;
            }
        }
        for (Door door : room.doors) {
            field[door.y][door.x] = CellTypes.DOOR;
        }
    }

    public Map<Integer, Room> getRooms() {
        return rooms;
    }

    public CellTypes[][] getField() {
        return field;
    }
}
