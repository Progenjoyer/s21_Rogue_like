package s21.domain.map;

import java.util.concurrent.ThreadLocalRandom;

public class Utillity {
    public static final int GAME_WIDTH = 90;
    public static final int GAME_HEIGHT = 45;
    public static final int ZONE_WIDTH = GAME_WIDTH / 3;
    public static final int ZONE_HEIGHT = GAME_HEIGHT / 3;
    public static final int MIN_ROOM_WIDTH = 5;
    public static final int MIN_ROOM_HEIGHT = 5;
    public static final int MAX_ROOM_WIDTH = ZONE_WIDTH - 5;
    public static final int MAX_ROOM_HEIGHT = ZONE_HEIGHT - 5;
    public static final int MIN_DOOR_NUMBERS = 1;
    public static final int MAX_DOOR_NUMBERS = 3;

    public static int random(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    // Вспомогательный метод (манхэттен)
    public static int manhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public static boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < Utillity.GAME_WIDTH && y < Utillity.GAME_HEIGHT;
    }
}
