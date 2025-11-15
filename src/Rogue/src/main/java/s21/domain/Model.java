package s21.domain;

import s21.domain.entity.Character;
import s21.domain.entity.Direction;
import s21.domain.map.CurrentMap;
import s21.domain.map.Field;

public class Model {
    private Field field;
    private CurrentMap currentMap;

    public Model() {
        field = new Field();
        currentMap = new CurrentMap(field);
    }

    public void moveCreatures() {
        //currentMap.moveCreatures();
    }

    public void movePlayer(Direction direction) {
        field.movePlayer(direction);
    }
}
