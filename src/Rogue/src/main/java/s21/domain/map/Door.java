package s21.domain.map;

public class Door {
    public final int x;
    public final int y;
    public final Side side;

    public enum Side { TOP, BOTTOM, LEFT, RIGHT }

    public Door(int x, int y, Side side) {
        this.x = x;
        this.y = y;
        this.side = side;
    }
}
