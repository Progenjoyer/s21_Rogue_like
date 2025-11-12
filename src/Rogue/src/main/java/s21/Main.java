package s21;

import s21.domain.map.CurrentMap;
import s21.domain.map.CellTypes;
import s21.domain.map.Field;
import s21.domain.map.Utillity;

public class Main {
    public static void main(String[] args) {
        Field currentField = new Field();
        CurrentMap map = new CurrentMap(currentField);
        map.generateMap();
        CellTypes[][] field = currentField.getField();
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                switch (field[y][x]) {
                    case ROOM -> System.out.print(".");
                    case DOOR -> System.out.print("+");
                    case ROAD -> System.out.print("#");
                    case PERSON ->  System.out.print("@");
                    case NEXT_LEVEL -> System.out.print("!");
                    case ZOMBIE ->  System.out.print("Z");
                    case OGRE ->  System.out.print("O");
                    case VAMPIRE ->  System.out.print("V");
                    case GHOST ->  System.out.print("G");
                    case SNAKE ->  System.out.print("S");
                    case FOOD ->  System.out.print("F");
                    case POTION ->   System.out.print("P");
                    case SCROLL ->   System.out.print("{");
                    case WEAPON ->   System.out.print("W");
                    default -> System.out.print("/");
                }
            }
            System.out.println();
        }
    }
}
