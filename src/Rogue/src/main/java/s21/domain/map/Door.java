package s21.domain.map;

public class Door {
    public final int x;
    public final int y;
    public final Sides side;
    private Status status;

    public enum Status {
        UNUSED,   // дверь еще не соединена
        CONNECTED // дверь соединена коридором
    }

    public Door(int x, int y, Sides side) {
        this.x = x;
        this.y = y;
        this.side = side;
        this.status = Status.UNUSED;
    }

    public Sides getSide() {
        return side;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
