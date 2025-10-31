package s21.domain.map;

public class Field {
    private static final CellTypes[][] field = new CellTypes[Utillity.GAME_HEIGHT][Utillity.GAME_WIDTH];

    public static void initGame() {
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                field[y][x] = CellTypes.EMPTY;
            }
        }
    }

    public static void addRoomToField(Room room) {
        for (int y = room.y; y < room.y + room.height; y++) {
            for (int x = room.x; x < room.x + room.width; x++) {
                field[y][x] = CellTypes.ROOM;
            }
        }
        for (Door door : room.doors) {
            field[door.y][door.x] = CellTypes.DOOR;
        }
    }

    public void setRoadIfEmptyOrWall(int x, int y) {
        if (!Utillity.inBounds(x, y)) return;
        CellTypes t = field[y][x];
        if (t == CellTypes.EMPTY || t == CellTypes.WALL) {
            field[y][x] = CellTypes.ROAD;
        }
    }

    public static CellTypes[][] getField() {
        return field;
    }
}
