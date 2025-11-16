package s21.domain.map;

import s21.domain.utill.Utillity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Room {
    private int x, y;
    private int width;
    private int height;
    private boolean startRoom;
    private boolean endRoom;
    private List<Door> doors = new ArrayList<>();

    public void generateRoom(int zoneX, int zoneY, int zoneW, int zoneH) {
        height = Utillity.random(Utillity.MIN_ROOM_HEIGHT, Utillity.MAX_ROOM_HEIGHT);
        width = Utillity.random(Utillity.MIN_ROOM_WIDTH, Utillity.MAX_ROOM_WIDTH);
        int safeZoneX = zoneX + 1;
        int safeZoneY = zoneY + 1;
        int safeZoneW = zoneW - 2;
        int safeZoneH = zoneH - 2;
        int xMax = Math.min(safeZoneX + safeZoneW - width, Utillity.GAME_WIDTH - width - 2);
        int yMax = Math.min(safeZoneY + safeZoneH - height, Utillity.GAME_HEIGHT - height - 2);
        x = Utillity.random(Math.max(1, safeZoneX), Math.max(1, xMax));
        y = Utillity.random(Math.max(1, safeZoneY), Math.max(1, yMax));
    }

    public void generateDoors(Set<Sides> allowedSides, boolean is_corner) {
        List<Sides> available = new ArrayList<>(allowedSides);
        int doorCount;
        if (!is_corner) {
            doorCount = Utillity.random(Utillity.MIN_DOOR_NUMBERS, Utillity.MAX_DOOR_NUMBERS);
        } else {
            doorCount = 2;
        }
        doorCount = Math.max(0, Math.min(doorCount, available.size()));
        for (int i = 0; i < doorCount; i++) {
            int sideIndex = Utillity.random(0, available.size() - 1);
            Sides side = available.remove(sideIndex);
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

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Door> getDoors() {
        return doors;
    }

    public boolean getStartRoom() {
        return startRoom;
    }
    public void setStartRoom(boolean startRoom) {
        this.startRoom = startRoom;
    }
    public boolean getEndRoom() {
        return endRoom;
    }
    public void setEndRoom(boolean endRoom) {
        this.endRoom = endRoom;
    }
}
