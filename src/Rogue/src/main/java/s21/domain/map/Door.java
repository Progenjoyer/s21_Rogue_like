package s21.domain.map;

public class Door {
    public final int x;
    public final int y;
    public final Sides side;

    public Door(int x, int y, Sides side) {
        this.x = x;
        this.y = y;
        this.side = side;
    }

    public Sides getSide() { return side; }
}
