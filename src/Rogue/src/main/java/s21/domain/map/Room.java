package s21.domain.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Room {
    public int x, y;
    public int width;
    public int height;
    public List<Door> doors = new ArrayList<Door>();

    public void generateRoom(int zoneX, int zoneY, int zoneW, int zoneH) {
        height = Utillity.random(Utillity.MIN_ROOM_HEIGHT, Utillity.MAX_ROOM_HEIGHT);
        width = Utillity.random(Utillity.MIN_ROOM_WIDTH, Utillity.MAX_ROOM_WIDTH);
        int xMax = zoneX + zoneW - width;
        int yMax = zoneY + zoneH - height;
        if (xMax < zoneX) {
            xMax = zoneX;
        }
        if (yMax < zoneY) {
            yMax = zoneY;
        }
        x = Utillity.random(zoneX, xMax);
        y = Utillity.random(zoneY, yMax);
    }

    public void generateDoors(Set<Door.Side> allowedSides) {
        int doorCount = Utillity.random(Utillity.MIN_DOOR_NUMBERS, Utillity.MAX_DOOR_NUMBERS);
        List<Door.Side> available = new ArrayList<>(allowedSides);

        for (int i = 0; i < doorCount; i++) {
            int sideIndex = Utillity.random(0, available.size() - 1);
            Door.Side side = available.get(sideIndex);
            available.remove(side);
            int doorX = 0;
            int doorY = 0;

            switch (side) {
                case TOP -> {
                    doorX = Utillity.random(x + 1, x + width - 2);
                    doorY = y;
                }
                case BOTTOM -> {
                    doorX = Utillity.random(x + 1, x + width - 2);
                    doorY = y + height - 1;
                }
                case LEFT -> {
                    doorX = x;
                    doorY = Utillity.random(y + 1, y + height - 2);
                }
                case RIGHT -> {
                    doorX = x + width - 1;
                    doorY = Utillity.random(y + 1, y + height - 2);
                }
            }
            doors.add(new Door(doorX, doorY, side));
        }
    }


}
