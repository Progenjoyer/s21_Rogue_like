package s21;

import s21.domain.map.CurrentMap;
import s21.domain.map.CellTypes;
import s21.domain.map.Field;
import s21.domain.map.Utillity;

public class Main {
    public static void main(String[] args) {
        CurrentMap map = new CurrentMap();

        map.generateRooms();
        map.generateRoads();
        map.generateStartEndRoom();
        Field currentField = map.getFieldObject();
        CellTypes[][] field = currentField.getField();
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                switch (field[y][x]) {
                    case ROOM -> System.out.print(".");
                    case DOOR -> System.out.print("+");
                    case ROAD -> System.out.print("#");
                    default -> System.out.print("/");
                }
            }
            System.out.println();
        }
    }
}
